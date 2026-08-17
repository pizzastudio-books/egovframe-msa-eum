package kr.go.waterbill.sys;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 요청마다 식별자를 하나 만들어 로그에 붙는 값으로 둔다. 20.3절에서 만들었다.
 *
 * 헤더에 값이 이미 있으면 그것을 쓴다. 클러스터 밖에서 들어온 요청과 서비스끼리
 * 부른 요청을 같은 코드로 다룰 수 있다.
 *
 * MDC 는 SLF4J 가 스레드마다 들고 있는 값 저장소다. 여기 담아 두면 로그 문장
 * 110곳을 안 고쳐도 모든 줄에 이 값이 실린다.
 */
public class RequestIdFilter implements Filter {


    public void init(FilterConfig config) throws ServletException {
    }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        String requestId = request.getHeader(RequestId.HEADER);
        if (requestId == null || requestId.length() == 0) {
            requestId = RequestId.newId();
        }
        RequestId.put(requestId);

        // 응답에도 실어 보낸다. 창구 직원이 오류 화면을 캡처해 오면 그 값으로
        // 로그를 찾는다
        ((HttpServletResponse) res).setHeader(RequestId.HEADER, requestId);

        try {
            chain.doFilter(req, res);
        } finally {
            // 톰캣은 스레드를 다시 쓴다. 안 지우면 다음 요청이 앞 요청의 값을 단다
            RequestId.clear();
        }
    }

    public void destroy() {
    }
}
