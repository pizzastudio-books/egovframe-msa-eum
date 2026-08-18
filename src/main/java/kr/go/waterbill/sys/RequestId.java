package kr.go.waterbill.sys;

import java.net.URLConnection;
import java.util.UUID;

import org.slf4j.MDC;

/**
 * 요청 식별자를 다루는 자리. 20.3절.
 *
 * 필터와 따로 둔다. 필터는 서블릿 규격에 기대는데, 배치 파드에는 톰캣이 없어
 * 그 규격이 클래스패스에 없다. 밖으로 나가는 호출 10개이 이 클래스를 부르므로,
 * 필터와 한 파일에 두면 배치가 뜨다가 죽는다.
 *
 *   Exception in thread "main" java.lang.NoClassDefFoundError: javax/servlet/Filter
 */
public final class RequestId {

    public static final String HEADER = "X-Request-Id";
    public static final String MDC_KEY = "reqId";

    private RequestId() {
    }

    public static String newId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public static void put(String requestId) {
        MDC.put(MDC_KEY, requestId);
    }

    public static void clear() {
        MDC.remove(MDC_KEY);
    }

    public static String get() {
        return MDC.get(MDC_KEY);
    }

    /**
     * 밖으로 나가는 호출에 요청 식별자를 실어 준다.
     *
     * 외부 호출 자리 10개에서 부른다. 17.2절에서 시간 제한을 걸 때 고친 자리와
     * 같은 부분이다. 받는 쪽은 이 헤더를 읽어 자기 MDC 에 담는다.
     */
    public static void apply(URLConnection conn) {
        String requestId = MDC.get(MDC_KEY);
        if (requestId != null) {
            conn.setRequestProperty(HEADER, requestId);
        }
    }
}
