package e_one_dot.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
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
        String token = null;//request.getHeader("Authorization");

        // 헤더 대신 쿠키에서 ACCESS_TOKEN 찾기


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
}