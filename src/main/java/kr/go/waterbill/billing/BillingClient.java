package kr.go.waterbill.billing;

import kr.go.waterbill.sys.RequestId;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import kr.go.waterbill.external.CallLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import kr.go.waterbill.external.ExternalException;

/**
 * 요금 산정 서비스를 부른다. 16.3 절에서 만들었다.
 *
 * 그 전까지 계산은 같은 프로세스 안의 메서드 호출이었다. 지금은 망 호출이다.
 * 달라지는 것이 셋다.
 *
 *   1. 상대가 안 받으면 부과가 안 된다
 *   2. 상대가 느리면 그만큼 기다린다
 *   3. 단가표를 요청에 담아 보내야 한다
 *
 * 세 번째가 중요하다. 단가표를 이쪽이 들고 있으면 본체와 새 서비스가 서로 다른
 * 단가표를 볼 수 있고, 그러면 같은 검침값에 다른 요금이 나온다.
 *
 * 시간 제한은 CallLimit 이 건다. 값은 설정에 있다(17.3절).
 */
@Component
public class BillingClient {

    private static final Logger log = LoggerFactory.getLogger(BillingClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            // 상대가 칸을 더 보내도 읽는다. 서비스가 갈리면 양쪽 판이 서로 다른
            // 시점에 올라간다. 새 칸이 하나 생겼다고 부과가 중단되면 안 된다.
            .configure(com.fasterxml.jackson.databind.DeserializationFeature
                    .FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Value("${billing.service.url}")
    private String baseUrl;

    @Resource
    private CallLimit callLimit;

    @Resource
    private BillMapper billMapper;

    /** 한 건 계산. 조정 담당자가 상세 화면에서 다시 부과할 때 쓴다. */
    public CalcResult calculate(String useTypeCd, BigDecimal useTon, TariffVO tariff,
                                List<TariffStepVO> stepList, BigDecimal discountRate) {

        Map<String, Object> body = requestOf(useTypeCd, useTon, tariff, stepList, discountRate);
        String json = call("/api/billing/calc", MAPPER.valueToTree(body).toString());
        try {
            return MAPPER.readValue(json, CalcResult.class);
        } catch (Exception e) {
            throw new ExternalException("BILLING", "계산 결과를 읽지 못했습니다.", e);
        }
    }

    /**
     * 구역 하나를 한 번에 계산한다.
     *
     * 건마다 부르면 망 왕복이 대상 건수만큼 쌓인다. 그리고 그 왕복이 전부
     * 트랜잭션 안에서 일어난다(16.2절). 한 번에 보내고 한 번에 받는다.
     */
    public List<CalcResult> calculateAll(List<CalcInput> inputList) {
        List<Map<String, Object>> body = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < inputList.size(); i++) {
            CalcInput in = inputList.get(i);
            body.add(requestOf(in.useTypeCd, in.useTon, in.tariff, in.stepList,
                    in.discountRate, in.requestId));
        }
        String json = call("/api/billing/calc-batch", MAPPER.valueToTree(body).toString());
        try {
            CalcResult[] arr = MAPPER.readValue(json, CalcResult[].class);
            List<CalcResult> out = new ArrayList<CalcResult>(arr.length);
            for (int i = 0; i < arr.length; i++) {
                out.add(arr[i]);
            }
            return out;
        } catch (Exception e) {
            throw new ExternalException("BILLING", "계산 결과를 읽지 못했습니다.", e);
        }
    }

    private Map<String, Object> requestOf(String useTypeCd, BigDecimal useTon, TariffVO tariff,
                                          List<TariffStepVO> stepList, BigDecimal discountRate) {
        return requestOf(useTypeCd, useTon, tariff, stepList, discountRate, null);
    }

    /**
     * 요청 식별자를 함께 보낸다. 17.5 절에서 넣었다.
     *
     * 같은 부과 연월의 같은 수용가는 늘 같은 식별자다. 재시도로 같은 요청이 두 번
     * 도착해도 받는 쪽이 앞서 낸 결과를 그대로 돌려준다.
     */
    private Map<String, Object> requestOf(String useTypeCd, BigDecimal useTon, TariffVO tariff,
                                          List<TariffStepVO> stepList, BigDecimal discountRate,
                                          String requestId) {
        Map<String, Object> body = new HashMap<String, Object>();
        if (requestId != null) {
            body.put("requestId", requestId);
        }
        body.put("useTypeCd", useTypeCd);
        body.put("useTon", useTon);
        body.put("tariff", tariff);
        body.put("stepList", stepList);
        body.put("discountRate", discountRate == null ? BigDecimal.ZERO : discountRate);
        return body;
    }

    private String call(String path, String payload) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(baseUrl + path);
            conn = (HttpURLConnection) url.openConnection();
            // 요청 식별자를 실어 보낸다. 받는 쪽이 같은 값으로 로그를 남긴다(20.3절)
            RequestId.apply(conn);
            callLimit.applyScreen(conn);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            OutputStream out = conn.getOutputStream();
            out.write(payload.getBytes("UTF-8"));
            out.flush();
            out.close();

            int status = conn.getResponseCode();
            if (status != 200) {
                throw new ExternalException("BILLING", "요금 산정 응답 코드가 " + status + " 입니다.");
            }
            return readBody(conn);

        } catch (ExternalException e) {
            throw e;
        } catch (Exception e) {
            log.error("요금 산정 서비스를 부르지 못했습니다. 경로 " + path, e);
            throw new ExternalException("BILLING", "요금 산정 호출에 실패했습니다.", e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readBody(HttpURLConnection conn) throws Exception {
        InputStream in = conn.getInputStream();
        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int len = in.read(chunk);
        while (len > 0) {
            buf.write(chunk, 0, len);
            len = in.read(chunk);
        }
        in.close();
        return new String(buf.toByteArray(), "UTF-8");
    }

    /** 일괄 계산에 넣는 한 건. */
    public static class CalcInput {

        public final String useTypeCd;
        public final BigDecimal useTon;
        public final TariffVO tariff;
        public final List<TariffStepVO> stepList;
        public final BigDecimal discountRate;

        /** 부과 연월과 수용가 번호를 이어 만든 값. 17.5절. */
        public final String requestId;

        public CalcInput(String useTypeCd, BigDecimal useTon, TariffVO tariff,
                         List<TariffStepVO> stepList, BigDecimal discountRate) {
            this(useTypeCd, useTon, tariff, stepList, discountRate, null);
        }

        public CalcInput(String useTypeCd, BigDecimal useTon, TariffVO tariff,
                         List<TariffStepVO> stepList, BigDecimal discountRate,
                         String requestId) {
            this.requestId = requestId;
            this.useTypeCd = useTypeCd;
            this.useTon = useTon;
            this.tariff = tariff;
            this.stepList = stepList;
            this.discountRate = discountRate;
        }
    }
}
