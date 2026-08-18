package kr.go.waterbill.external;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 문자 발송 연계.
 *
 * 보낸 내용은 tb_sms_log 에 남긴다. 여기도 타임아웃이 없다.
 * 고지서 문자 발송은 한 달에 한 번 몇 만 건을 한 건씩 보낸다. 17장에서 다룬다.
 */
@Component
public class SmsClient {

    private static final Logger log = LoggerFactory.getLogger(SmsClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** 문자 한 통에 들어가는 글자 수. 넘으면 잘라서 보낸다. */
    private static final int MAX_LENGTH = 80;

    @Value("${external.sms.url}")
    private String baseUrl;

    @Resource
    private CallLimit callLimit;

    @Resource
    private SmsLogMapper smsLogMapper;

    /**
     * 문자 한 통을 보내고 결과 코드를 돌려준다.
     * 발송에 실패해도 예외를 올리지 않는다. 고지서 발송 배치가 한 건 때문에 중단되면
     * 다음 건이 못 나가기 때문에 2015년에 이렇게 바꿨다.
     */
    public String send(String custNo, String mobileNo, String msg) {

        String text = msg;
        if (text != null && text.length() > MAX_LENGTH) {
            text = text.substring(0, MAX_LENGTH);
        }

        String resultCd = "90";
        try {
            Map<String, Object> body = new HashMap<String, Object>();
            body.put("callback", "0313334000");
            body.put("mobileNo", mobileNo);
            body.put("msg", text);

            Map<String, Object> result = call("/send", body);
            Object code = result.get("resultCd");
            if (code != null) {
                resultCd = String.valueOf(code);
            } else {
                resultCd = "00";
            }
        } catch (Exception e) {
            // 지저분한 부분 — 예외를 삼키고 로그만 남긴다. 실패한 건은 로그에만 남는다.
            log.error("문자를 보내지 못했습니다. 수용가 " + custNo + " 번호 " + mobileNo, e);
            resultCd = "90";
        }

        writeLog(custNo, mobileNo, text, resultCd);
        return resultCd;
    }

    private void writeLog(String custNo, String mobileNo, String msg, String resultCd) {
        try {
            SmsLogVO smsLog = new SmsLogVO();
            smsLog.setCustNo(custNo);
            smsLog.setMobileNo(mobileNo);
            smsLog.setMsg(msg);
            smsLog.setResultCd(resultCd);
            smsLogMapper.insertSmsLog(smsLog);
        } catch (Exception e) {
            // 지저분한 부분 — 이력을 못 남겨도 발송은 그대로 진행한다.
            log.error("문자 발송 이력을 남기지 못했습니다. 번호 " + mobileNo, e);
        }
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
            /* 타임아웃을 설정하지 않는다. */

            OutputStream out = conn.getOutputStream();
            out.write(MAPPER.writeValueAsBytes(body));
            out.flush();
            out.close();

            int status = conn.getResponseCode();
            if (status != 200) {
                throw new ExternalException("SMS",
                        "문자 발송 응답 코드가 " + status + " 입니다.");
            }
            return parse(readBody(conn));

        } catch (ExternalException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalException("SMS", "문자 발송 호출에 실패했습니다.", e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readBody(HttpURLConnection conn) throws Exception {
        InputStream in = conn.getInputStream();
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
            log.error("문자 발송 응답을 읽지 못했습니다. 응답 " + json, e);
            return new HashMap<String, Object>();
        }
    }
}
