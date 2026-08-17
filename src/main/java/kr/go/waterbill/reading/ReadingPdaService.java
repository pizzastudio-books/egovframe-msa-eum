package kr.go.waterbill.reading;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;
import kr.go.waterbill.external.CallLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 검침 단말 연계.
 *
 * 검침원은 현장에서 휴대 단말에 지침을 적는다. 단말은 위탁 업체 서버로 보내고, 이 시스템은
 * 그 서버에서 하루치를 받아 온다. 2015년에 위탁 검침을 시작하면서 만들었다.
 *
 * HttpURLConnection 을 그대로 쓴다. 연결 제한 시간과 읽기 제한 시간을 걸지 않았다.
 * 상대 서버가 응답을 늦게 주면 이쪽 스레드가 그만큼 잡혀 있는다. 2019년에 상대 서버가
 * 느려지자 검침 화면 전체가 응답하지 않은 사고가 있었다. 17장에서 이 문제를 다룬다.
 */
@Service
public class ReadingPdaService {

    private static final Logger log = LoggerFactory.getLogger(ReadingPdaService.class);

    /** 위탁 업체 서버 주소. 여기에 박아 두었다. 주소가 바뀌면 war 를 다시 만든다 */
    private static final String PDA_URL = "http://localhost:18081/pda/reading";

    @Resource
    private CallLimit callLimit;

    @Resource
    private ReadingService readingService;

    /**
     * 하루치 검침 데이터를 받아 반영한다.
     *
     * 응답은 줄마다 `수용가번호,지침,검침일` 이다. 2015년에 정한 서식이고 그대로 쓴다.
     */
    public int fetchAndSave(String readYm, String readDate, String readerId) {

        List<ReadingVO> list = fetch(readYm, readDate);
        int saved = 0;

        for (int i = 0; i < list.size(); i++) {
            ReadingVO reading = list.get(i);
            try {
                readingService.saveReading(reading, readerId);
                saved++;
            } catch (Exception e) {
                // 한 건이 틀려도 나머지는 넣는다. 틀린 건은 로그에만 남는다
                log.error("단말 검침 반영 실패: 수용가=" + reading.getCustNo(), e);
            }
        }
        log.info("단말 검침 반영: 연월={} 받은건수={} 넣은건수={}",
                new Object[]{readYm, list.size(), saved});
        return saved;
    }

    private List<ReadingVO> fetch(String readYm, String readDate) {

        List<ReadingVO> list = new ArrayList<ReadingVO>();
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(PDA_URL + "?ym=" + readYm + "&dt=" + readDate);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyBatch(conn);
            conn.setRequestMethod("GET");
            // 제한 시간을 걸지 않았다. 상대가 안 끊으면 여기서 계속 기다린다
            conn.connect();

            reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String line = reader.readLine();
            SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");

            while (line != null) {
                String[] column = line.split(",");
                if (column.length >= 3) {
                    ReadingVO reading = new ReadingVO();
                    reading.setReadYm(readYm);
                    reading.setCustNo(column[0].trim());
                    reading.setCurrIdx(new BigDecimal(column[1].trim()));
                    reading.setReadDt(format.parse(column[2].trim()));
                    reading.setReadTypeCd("10");
                    list.add(reading);
                }
                line = reader.readLine();
            }
        } catch (Exception e) {
            // 예외를 삼킨다. 못 받아 온 날은 목록이 비어 있고 아침에 아무도 모른다
            log.error("검침 단말 연계 실패: 연월=" + readYm + " 검침일=" + readDate, e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignore) {
                    log.debug("응답 닫기 실패", ignore);
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
        return list;
    }
}
