package kr.go.waterbill.billing.sys;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 부르는 쪽이 실어 보낸 요청 식별자를 받아 자기 로그에도 단다. 20.3절.
 *
 * 헤더 이름은 세 서비스가 같아야 한다. 이 이름은 21.4절 산출물 묶음의 연계
 * 명세에 적는다.
 *
 * 본체는 서블릿 3.1 규격이라 web.xml에 등록했다. 이쪽은 부트 3.x 라 빈으로
 * 두면 잡힌다. 하는 일은 같다.
 */
@Component
@Order(1)
public class RequestIdFilter implements Filter {

    public static final String HEADER = "X-Request-Id";
    public static final String MDC_KEY = "reqId";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        String requestId = ((HttpServletRequest) req).getHeader(HEADER);
        if (requestId == null || requestId.isEmpty()) {
            requestId = UUID.randomUUID().toString().substring(0, 8);
        }
        MDC.put(MDC_KEY, requestId);
        try {
            chain.doFilter(req, res);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
