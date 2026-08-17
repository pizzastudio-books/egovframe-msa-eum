package kr.go.waterbill.sign.api;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 부르는 쪽이 누구인지 확인한다. 18.4 절에서 넣었다.
 *
 * 그 전에는 클러스터 안의 아무 파드나 서명을 받아 갈 수 있었다. 다른
 * 네임스페이스에서 불러도 서명값이 나왔다.
 *
 * 여기서는 미리 나눠 준 토큰을 확인한다. 토큰은 시크릿에 있고 본체 파드에만
 * 넣는다. 서명은 고지서에 찍히는 값이라 아무나 받아 가면 안 된다.
 *
 * 준비 상태 검사 경로는 확인하지 않는다. kubelet 은 토큰을 안 들고 온다.
 */
@Component
public class TokenFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TokenFilter.class);

    @Value("${sign.token:}")
    private String token;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {

        String path = req.getRequestURI();
        if (token.isEmpty() || path.startsWith("/actuator")) {
            chain.doFilter(req, res);
            return;
        }
        String got = req.getHeader("X-Waterbill-Token");
        if (!token.equals(got)) {
            log.warn("토큰이 맞지 않아 거절합니다. 부른 곳 {}", req.getRemoteAddr());
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json; charset=UTF-8");
            res.getWriter().write("{\"error\":\"토큰이 없거나 맞지 않습니다.\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}
