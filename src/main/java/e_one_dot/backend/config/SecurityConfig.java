package e_one_dot.backend.config;


import e_one_dot.backend.common.auth.JwtAuthenticationFilter;
import e_one_dot.backend.common.auth.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final CorsConfigurationSource corsConfigurationSource;

    // HttpSecurity는 서버가 켜지는 동시에 준비되는 객체다
    // http 객체 안에 .csrf등의 메서드를 사용한다
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtTokenProvider jwtTokenProvider) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource)) // 🔥 WebConfig CORS 적용
                .csrf(csrf -> csrf.disable()) // 테스트를 위해 방어 체계(CSRF) 비활성화
                .authorizeHttpRequests(auth -> auth // 어떤 URL을 열고 닫을지 설정
                        // 해당하는 링크들은 보안 검사 X. 나머지는 검사 O
                        .requestMatchers(/*"/**",*/ "/swagger-ui/**", "/v3/api-docs/**",
                                "/api/auth/magic-link", "/api/auth/verify-magic-link", "/api/auth/reissue",
                                "/api/login/oauth2/**", "/api/pouches/*/share", "/health",
                                "/error").permitAll()
                        .anyRequest().authenticated() // 그 외 요청은 인증 필요하다고 하는 부분임
                )
                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenProvider),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
