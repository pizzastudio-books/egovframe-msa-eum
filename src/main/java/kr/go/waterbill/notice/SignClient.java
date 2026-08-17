package kr.go.waterbill.notice;

import kr.go.waterbill.sys.RequestId;
import java.io.InputStream;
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

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import kr.go.waterbill.external.CallLimit;

/**
 * 전자서명 서비스를 부른다. 18.2 절에서 만들었다.
 *
 * 그 전까지 서명은 같은 프로세스 안의 JNI 호출이었다. 지금은 망 호출이다.
 * 요금 산정(16장)과 같은 구조이고 같은 대가를 치른다.
 *
 * 서명이 안 되면 고지서는 그대로 나간다. 이것은 18 장에서 만든 성질이 아니라
 * 원래 그랬다(SignService 주석). 달라진 것은 그 실패가 망 문제로도 생긴다는 점이다.
 */
@Component
public class SignClient {

    private static final Logger log = LoggerFactory.getLogger(SignClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Value("${sign.service.url}")
    private String baseUrl;

    /** 서명 서비스에 낼 토큰. 18.4절에서 넣었다. 시크릿에 있다. */
    @Value("${sign.token:}")
    private String token;

    @Resource
    private CallLimit callLimit;

    /** 서명값을 16진수 문자열로 돌려준다. 못 받으면 null 이다. */
    public String sign(byte[] data) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("data", toHex(data));
        Map<?, ?> result = call("/api/sign", body);
        if (result == null) {
            return null;
        }
        Object value = result.get("signValue");
        return value == null ? null : String.valueOf(value);
    }

    /** 서명값이 맞는지 확인한다. 못 물어보면 true 로 둔다. */
    public boolean verify(byte[] data, String signValue) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("data", toHex(data));
        body.put("signValue", signValue);
        Map<?, ?> result = call("/api/sign/verify", body);
        if (result == null) {
            return true;
        }
        return Boolean.TRUE.equals(result.get("valid"));
    }

    private Map<?, ?> call(String path, Map<String, Object> body) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(baseUrl + path);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyBatch(conn);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            if (!token.isEmpty()) {
                conn.setRequestProperty("X-Waterbill-Token", token);
            }
            conn.setDoOutput(true);

            OutputStream out = conn.getOutputStream();
            out.write(MAPPER.writeValueAsBytes(body));
            out.flush();
            out.close();

            if (conn.getResponseCode() != 200) {
                log.error("서명 서비스 응답 코드가 {} 입니다.", Integer.valueOf(conn.getResponseCode()));
                return null;
            }
            return MAPPER.readValue(readBody(conn), Map.class);

        } catch (Exception e) {
            log.error("서명 서비스를 부르지 못했습니다. 경로 " + path, e);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readBody(HttpURLConnection conn) throws Exception {
        InputStream in = conn.getInputStream();
        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int len = in.read(chunk);
        while (len > 0) {
            buf.write(chunk, 0, len);
            len = in.read(chunk);
        }
        in.close();
        return new String(buf.toByteArray(), "UTF-8");
    }

    private static String toHex(byte[] value) {
        StringBuilder sb = new StringBuilder(value.length * 2);
        for (int i = 0; i < value.length; i++) {
            sb.append(String.format("%02x", Byte.valueOf(value[i])));
        }
        return sb.toString();
    }
}
