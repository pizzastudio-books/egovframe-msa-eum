package kr.go.waterbill.billing;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import kr.go.waterbill.external.CallLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 지방재정 시스템 연계.
 *
 * 부과가 끝나면 구역별 요약을 넘긴다. 세입 관리 쪽에서 이 값으로 세입 예산을 잡는다.
 *
 * HttpURLConnection을 그대로 쓰고 타임아웃을 걸지 않았다. 상대가 안 받으면 여기서
 * 응답이 올 때까지 계속 기다리고, 그 사이 부과 트랜잭션도 열린 채로 남는다. 17장에서 다룬다.
 */
@Service
public class BillLinkService {

    @javax.annotation.Resource
    private CallLimit callLimit;

    private static final Logger log = LoggerFactory.getLogger(BillLinkService.class);

    @Value("${external.gov.url}")
    private String govUrl;

    public void sendBillSummary(String billYm, String areaCd, int count, BigDecimal sum) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(govUrl + "/bill/summary");
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyScreen(conn);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            // 타임아웃을 안 걸었다. setConnectTimeout도 setReadTimeout도 없다.

            String body = "{\"billYm\":\"" + billYm + "\","
                    + "\"areaCd\":\"" + areaCd + "\","
                    + "\"count\":" + count + ","
                    + "\"totalAmt\":" + sum.toPlainString() + "}";

            OutputStream out = conn.getOutputStream();
            out.write(body.getBytes("UTF-8"));
            out.flush();
            out.close();

            int status = conn.getResponseCode();
            String message = readBody(conn);
            if (status != 200) {
                log.warn("지방재정 연계 응답이 200이 아니다 status={} body={}",
                        Integer.valueOf(status), message);
                return;
            }
            log.info("지방재정 연계 전송 billYm={} areaCd={} 건수={}",
                    new Object[] { billYm, areaCd, Integer.valueOf(count) });

        } catch (Exception e) {
            // 연계가 안 되어도 부과는 이미 끝났다. 로그만 남기고 넘어간다.
            // 다시 보내는 절차가 없어서 담당자가 다음 날 전화로 확인한다.
            log.error("지방재정 연계 전송 실패 billYm=" + billYm + " areaCd=" + areaCd, e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readBody(HttpURLConnection conn) {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder buffer = new StringBuilder();
            String line = reader.readLine();
            while (line != null) {
                buffer.append(line);
                line = reader.readLine();
            }
            return buffer.toString();
        } catch (Exception e) {
            log.error("지방재정 연계 응답을 읽지 못했다", e);
            return "";
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e) {
                    log.error("지방재정 연계 응답을 닫지 못했다", e);
                }
            }
        }
    }
}
