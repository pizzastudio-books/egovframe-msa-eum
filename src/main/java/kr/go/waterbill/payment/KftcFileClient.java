package kr.go.waterbill.payment;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import kr.go.waterbill.external.CallLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 금융결제원 연계.
 *
 * 2013년에 만든 그대로다. HttpURLConnection 을 쓰고 타임아웃을 걸지 않았다.
 * 상대 기관이 응답을 안 주면 이 스레드가 계속 잡혀 있다. 그래서 자동이체 청구를
 * 보내는 시간대에 창구 화면이 함께 느려진다. 17장에서 다룬다.
 */
@Component
public class KftcFileClient {

    @javax.annotation.Resource
    private CallLimit callLimit;

    private static final Logger log = LoggerFactory.getLogger(KftcFileClient.class);

    @Value("${external.kftc.url}")
    private String kftcUrl;

    /**
     * 청구 파일을 보낸다. 파일 내용을 그대로 본문에 담는다.
     *
     * 실패하면 false 를 낸다. 무엇 때문에 실패했는지는 로그에만 남는다.
     */
    public boolean sendRequestFile(String filePath, String billYm) {
        HttpURLConnection conn = null;
        FileInputStream in = null;
        try {
            URL url = new URL(kftcUrl + "/autodebit/request?billYm=" + billYm);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyBatch(conn);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "text/plain; charset=EUC-KR");
            // 상대 기관 서식이 EUC-KR 고정이다. 3장에서 컨테이너 문자셋 문제로 다시 나온다.

            File file = new File(filePath);
            in = new FileInputStream(file);
            OutputStream out = conn.getOutputStream();
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            out.flush();
            out.close();

            int code = conn.getResponseCode();
            log.info("자동이체 청구 전송. 파일={} 응답코드={}", filePath, Integer.valueOf(code));
            return code == 200;
        } catch (Exception e) {
            // 예외를 삼키고 로그만 남긴다. 전송 실패가 화면에 안 나온다.
            log.error("자동이체 청구 전송 실패. 파일=" + filePath, e);
            return false;
        } finally {
            close(in);
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * 결과를 받는다. 레코드 하나가 한 행이고 쉼표로 갈라져 있다.
     *
     * 수용가번호,결과코드,금액 이렇게 3개다. 받지 못하면 null 을 낸다.
     */
    public String receiveResult(long reqSeq) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(kftcUrl + "/autodebit/result?reqSeq=" + reqSeq);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            conn.setRequestMethod("GET");
            // 여기도 타임아웃이 없다.

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "EUC-KR"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            log.error("자동이체 결과 수신 실패. 청구번호=" + reqSeq, e);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private void close(FileInputStream in) {
        if (in == null) {
            return;
        }
        try {
            in.close();
        } catch (Exception e) {
            log.warn("파일 닫기 실패", e);
        }
    }
}
