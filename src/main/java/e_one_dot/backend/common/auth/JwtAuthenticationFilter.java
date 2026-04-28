package e_one_dot.backend.common.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 헤더에서 토큰 꺼내기
        //request.getHeader("Authorization");
        // String token = null;
        String token = resolveToken(request);
        // 토큰이 존재하고 검증에 통과하면 인증 정보 저장
        if(token != null && jwtTokenProvider.validateToken(token)) {
            Authentication auth = jwtTokenProvider.getAuthentication(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }


        // 헤더 대신 쿠키에서 ACCESS_TOKEN 찾기
        /*if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {

                System.out.println("찾은 쿠키 이름 : " + cookie.getName());

                if ("ACCESS_TOKEN".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        } else {
            System.out.println("쿠키가 아예 없습니다!!!!!!!!!!!!!!!!!!");
        }*/



        // 2. Bearer 로 시작하는지 확인하고 실제 토큰만 추출
        /*if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);

            // 3. 우리가 만든 Provider로 검증
            if (jwtTokenProvider.validateToken(token)) {
                // 4. 검증 통과 시 유저 정보를 시큐리티 컨텍스트에 저장
                Authentication auth = jwtTokenProvider.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }*/

        // 5. 다음 필터(혹은 컨트롤러)로 진행
        filterChain.doFilter(request, response);
    }
    /**
     * 다양한 경로에서 토큰을 추출하는 헬퍼 메서드
     */
    private String resolveToken(HttpServletRequest request) {
        // 방법 A: Authorization 헤더 확인 (Bearer <token>)
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        // 방법 B: 쿠키 확인 (현재 로그상 REFRESH_TOKEN만 보이므로,
        // 만약 Access Token도 쿠키로 온다면 그 이름을 정확히 기입해야 합니다.)
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                // 현재 로그에 ACCESS_TOKEN이 없으므로 클라이언트가 보낸 이름을 확인하세요

                // 실시간 로그 확인용 (문제 해결 후 삭제 가능)
                System.out.println("찾은 쿠키 이름 : " + cookie.getName());

                if ("ACCESS_TOKEN".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}