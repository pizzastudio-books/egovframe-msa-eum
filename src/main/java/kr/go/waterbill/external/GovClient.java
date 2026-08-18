package kr.go.waterbill.external;

import kr.go.waterbill.sys.RequestId;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 행정정보 공동이용 연계. 주소와 세대주를 조회한다.
 *
 * 여기도 타임아웃이 없다. 공동이용센터는 새벽에 점검을 자주 하는데, 그 시간에 야간 배치가
 * 이 호출에 걸려 있으면 배치가 끝나지 않는다. 17장에서 다룬다.
 */
@Component
public class GovClient {

    @javax.annotation.Resource
    private CallLimit callLimit;

    private static final Logger log = LoggerFactory.getLogger(GovClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Value("${external.gov.url}")
    private String baseUrl;

    /** 도로명 주소 조회. 고지서 주소가 옛 지번일 때 이걸로 바꾼다. */
    public Map<String, Object> selectAddr(String custNo, String addr) {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("custNo", custNo);
        param.put("addr", addr);
        return call("/addr", param);
    }

    /** 세대주 조회. 감면 대상을 확인할 때 쓴다. */
    public Map<String, Object> selectHouseholder(String custNo, String addr) {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("custNo", custNo);
        param.put("addr", addr);
        return call("/householder", param);
    }

    private Map<String, Object> call(String path, Map<String, Object> param) {
        HttpURLConnection conn = null;
        try {
            StringBuilder query = new StringBuilder();
            java.util.Iterator<String> keys = param.keySet().iterator();
            while (keys.hasNext()) {
                String key = keys.next();
                Object value = param.get(key);
                if (value == null) {
                    continue;
                }
                if (query.length() > 0) {
                    query.append("&");
                }
                query.append(key).append("=")
                     .append(URLEncoder.encode(String.valueOf(value), "UTF-8"));
            }

            URL url = new URL(baseUrl + path + "?" + query.toString());
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyScreen(conn);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            /* 타임아웃을 설정하지 않는다. 상대가 응답할 때까지 기다린다. */

            int status = conn.getResponseCode();
            if (status != 200) {
                throw new ExternalException("GOV",
                        "행정정보 공동이용 응답 코드가 " + status + " 입니다. 경로 " + path);
            }
            return parse(readBody(conn));

        } catch (ExternalException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalException("GOV",
                    "행정정보 공동이용 호출에 실패했습니다. 경로 " + path, e);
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
            // 지저분한 부분 — 응답을 못 읽으면 로그만 남기고 빈 값을 돌려준다.
            log.error("행정정보 공동이용 응답을 읽지 못했습니다. 응답 " + json, e);
            return new HashMap<String, Object>();
        }
    }
}
