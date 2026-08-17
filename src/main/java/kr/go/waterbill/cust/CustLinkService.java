package kr.go.waterbill.cust;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import kr.go.waterbill.external.CallBreaker;
import kr.go.waterbill.external.CallLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 행정정보 공동이용 연계.
 *
 * 다자녀 감면을 판단하려면 세대원 수가 필요하다. 수용가를 등록할 때 이쪽에 물어본다.
 * 2015년에 만들었고 그 뒤로 손대지 않았다.
 */
@Service
public class CustLinkService {

    /** 연계 상대 이름. 차단을 상대마다 따로 센다. */
    private static final String TARGET = "GOV";

    @javax.annotation.Resource
    private CallLimit callLimit;

    @javax.annotation.Resource
    private CallBreaker callBreaker;

    private static final Logger log = LoggerFactory.getLogger(CustLinkService.class);

    @Value("${external.gov.url}")
    private String govUrl;

    /**
     * 세대원 수를 물어본다.
     *
     * 타임아웃을 걸어 두지 않았다. 상대 쪽이 응답을 안 주면 이 스레드는 끝까지 기다린다.
     * 톰캣 스레드가 여기서 하나씩 잠기고, 다 잠기면 화면 전체가 응답하지 않는다.
     * 7장에서 이 호출이 파드 재기동 뒤에 막히고, 17장에서 값을 정해 넣는다.
     */
    public int getFamilyCnt(String custNm, String addr) {
        // 17.4절. 막혀 있으면 안 부른다. 안 부르면 스레드가 안 잠긴다.
        if (!callBreaker.allow(TARGET)) {
            log.warn("행정정보 연계가 막혀 있어 세대원 수를 확인하지 않았습니다.");
            return 0;
        }
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        try {
            String query = "?nm=" + URLEncoder.encode(custNm, "UTF-8")
                    + "&addr=" + URLEncoder.encode(addr, "UTF-8");
            URL url = new URL(govUrl + "/family" + query);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyScreen(conn);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "text/plain");

            reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String line = reader.readLine();
            callBreaker.onSuccess(TARGET);
            if (line == null || line.trim().length() == 0) {
                return 0;
            }
            return Integer.parseInt(line.trim());
        } catch (Exception e) {
            // 연계가 안 되면 세대원 수를 0 으로 두고 등록은 그대로 진행한다.
            // 나중에 감면 대상에서 빠져 민원이 들어오는데, 로그를 봐야 알 수 있다. 20장에서 다룬다.
            callBreaker.onFailure(TARGET);
            log.error("행정정보 연계 실패 custNm=" + custNm, e);
            return 0;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignore) {
                    // 닫다가 나는 오류는 그냥 넘어간다
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
