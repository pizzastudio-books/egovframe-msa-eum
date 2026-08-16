package kr.go.waterbill.meter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.Calendar;
import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 노후 계량기 목록을 뽑는 야간 배치.
 *
 * 매일 새벽 3시 30분에 돈다. 웹 화면과 같은 프로세스 안에서 실행한다. 서버를 두 대로
 * 늘리면 두 대가 같은 시각에 같은 목록을 뽑는다. 11장에서 이 구조를 다시 본다.
 *
 * 결과는 서버 로컬 디스크에 파일로 쓴다. 다음 날 아침에 담당자가 그 파일을 내려받아
 * 교체 계획을 만든다.
 */
@Service
public class MeterBatchService {

    private static final Logger log = LoggerFactory.getLogger(MeterBatchService.class);

    /** 첨부 경로를 코드에 적어 두었다. 3장에서 이 경로가 컨테이너 밖으로 나간다 */
    private static final String ATTACH_DIR = "/data/attach";

    /** 설치한 지 이 햇수를 넘기면 교체 대상이다 */
    private static final int OLD_YEAR = 8;

    @Resource
    private MeterMapper meterMapper;

    @Scheduled(cron = "0 30 3 * * *")
    public void makeOldMeterList() {
        Calendar cal = Calendar.getInstance();
        int baseYear = cal.get(Calendar.YEAR) - OLD_YEAR;

        OutputStreamWriter writer = null;
        String filePath = ATTACH_DIR + "/meter/old_meter_"
                + new java.text.SimpleDateFormat("yyyyMMdd").format(cal.getTime()) + ".txt";
        try {
            List<MeterVO> list = meterMapper.selectOldMeterList(baseYear);

            File dir = new File(ATTACH_DIR + "/meter");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            writer = new OutputStreamWriter(new FileOutputStream(filePath), "MS949");
            writer.write("계량기번호|수용가번호|수용가명|급수구역|구경|설치일|경과연수\n");
            for (int i = 0; i < list.size(); i++) {
                MeterVO meter = list.get(i);
                writer.write(meter.getMeterNo() + "|" + meter.getCustNo() + "|"
                        + meter.getCustNm() + "|" + meter.getAreaNm() + "|"
                        + meter.getCaliber() + "|" + meter.getInstallDtStr() + "|"
                        + meter.getUsedYear() + "\n");
            }
            writer.flush();
            log.info("노후 계량기 목록 {} 건 {}", list.size(), filePath);
        } catch (Exception e) {
            // 배치가 실패해도 아무도 모른다. 로그 파일을 열어야 알 수 있다. 20장에서 다룬다.
            log.error("노후 계량기 목록 배치 실패 " + filePath, e);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception ignore) {
                    // 닫다가 나는 오류는 그냥 넘어간다
                }
            }
        }
    }
}
