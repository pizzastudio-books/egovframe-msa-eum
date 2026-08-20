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
import javax.servlet.http.HttpSession;

/**
 * 로그인 검사. 세션에 로그인 정보가 없으면 로그인 화면으로 보낸다.
 *
 * 익명으로 열어 둔 길이 하나 있다. 수용가가 고지서에 적힌 번호로 자기 요금을 조회하는
 * 화면이다. 민원 창구 문의를 줄이려고 2018년에 열었다.
 */
public class LoginFilter implements Filter {

    private static final String[] ANONYMOUS_PATHS = {
        "/login", "/logout", "/static/", "/bill/inquiry", "/health"
    };

    @Override
    public void init(FilterConfig config) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String uri = request.getRequestURI().substring(request.getContextPath().length());

        if (isAnonymous(uri)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        chain.doFilter(req, res);
    }

    private boolean isAnonymous(String uri) {
        if ("/".equals(uri)) {
            return true;
        }
        for (String path : ANONYMOUS_PATHS) {
            if (uri.startsWith(path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void destroy() {
    }
}
