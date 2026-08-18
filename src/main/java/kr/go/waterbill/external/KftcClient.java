package kr.go.waterbill.external;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 금융결제원 연계. 수납 조회와 자동이체 청구를 한다.
 *
 * 타임아웃을 설정하지 않았다. 상대가 응답하지 않으면 이 호출이 그대로 멈춰 있고,
 * 톰캣 처리 스레드도 같이 잡혀 있는다. 2022년 결제원 점검 때 화면 전체가 정지한 원인이
 * 이 자리였다. 17장에서 다룬다.
 *
 * 수납 쪽(kr.go.waterbill.payment.KftcClient)에도 같은 이름의 연계 클래스가 있다.
 * 2018년에 자동이체 청구 파일 전송을 급하게 넣으면서 새로 만든 것인데, 그때 이쪽으로
 * 합치지 못했다. 빈 이름이 같으므로 이쪽에 이름을 따로 준다. 13장에서 걸린다.
 */
@Component("externalKftcClient")
public class KftcClient {

    @javax.annotation.Resource
    private CallLimit callLimit;

    private static final Logger log = LoggerFactory.getLogger(KftcClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Value("${external.kftc.url}")
    private String baseUrl;

    /** 수납 결과 조회. 고지 한 건이 결제원에서 수납되었는지 확인한다. */
    public Map<String, Object> selectPayResult(String billYm, String custNo) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("billYm", billYm);
        body.put("custNo", custNo);
        return call("/pay/result", body);
    }

    /** 자동이체 청구. 한 건씩 보낸다. 건수가 많은 달은 이 반복이 밤새 돈다. */
    public Map<String, Object> requestDebit(String billYm, String custNo,
                                            String bankCd, String accountNo,
                                            BigDecimal amt) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("billYm", billYm);
        body.put("custNo", custNo);
        body.put("bankCd", bankCd);
        body.put("accountNo", accountNo);
        body.put("amt", amt);
        return call("/debit/request", body);
    }

    /** 자동이체 청구 결과 내려받기. */
    public Map<String, Object> selectDebitResult(long reqSeq) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("reqSeq", Long.valueOf(reqSeq));
        return call("/debit/result", body);
    }

    private Map<String, Object> call(String path, Map<String, Object> body) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(baseUrl + path);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyBatch(conn);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            /*
             * 타임아웃을 설정하지 않는다. setConnectTimeout · setReadTimeout 이 없다.
             * 기본값이 0 이라 응답이 올 때까지 그대로 기다린다.
             */

            OutputStream out = conn.getOutputStream();
            out.write(MAPPER.writeValueAsBytes(body));
            out.flush();
            out.close();

            int status = conn.getResponseCode();
            String json = readBody(conn);
            if (status != 200) {
                throw new ExternalException("KFTC",
                        "금융결제원 응답 코드가 " + status + " 입니다. 경로 " + path);
            }
            return parse(json);

        } catch (ExternalException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalException("KFTC",
                    "금융결제원 연계 호출에 실패했습니다. 경로 " + path, e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readBody(HttpURLConnection conn) throws Exception {
        InputStream in;
        if (conn.getResponseCode() == 200) {
            in = conn.getInputStream();
        } else {
            in = conn.getErrorStream();
        }
        if (in == null) {
            return "";
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder buffer = new StringBuilder();
        String line = reader.readLine();
        while (line != null) {
            buffer.append(line);
            line = reader.readLine();
        }
        reader.close();
        return buffer.toString();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parse(String json) {
        if (json == null || json.length() == 0) {
            return new HashMap<String, Object>();
        }
        try {
            return MAPPER.readValue(json, Map.class);
        } catch (Exception e) {
            // 지저분한 부분 — 응답을 못 읽으면 로그만 남기고 빈 값을 돌려준다.
            log.error("금융결제원 응답을 읽지 못했습니다. 응답 " + json, e);
            return new HashMap<String, Object>();
        }
    }
}
