package e_one_dot.backend.controller;

import e_one_dot.backend.service.MagicLinkService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class LoginController {

    private final MagicLinkService magicLinkService;

    // ResponseEntity는 HTTP 응답(Response)의 세 가지 핵심 요소를 개발자가 직접 설정할 수 있게 해주는 클래스
    @PostMapping("/magic-link")
    public ResponseEntity<String> requestMagicLink(@RequestParam String email){
        magicLinkService.sendMagicLink(email);
        return ResponseEntity.ok("매직 링크가 발송되었습니다."); //ok() : 200으로 처리 후 파라미터로 body 메시지 전달
    }

    // 메일 인증 후 토큰 저장
    @GetMapping("/verify-magic-link")
    public ResponseEntity<String> verifyMagicLink(@RequestParam String token, HttpServletResponse response){
        // 서비스 호출하여 이메일 추출
        String email = magicLinkService.verifyMagicLink(token);

        // 재 로그인용 토큰 생성
        String accessToken = magicLinkService.createAccessToken(email);

        // 쿠키 생성
        Cookie cookie = new Cookie("AUTH_TOKEN", accessToken);
        cookie.setHttpOnly(true); // JS에서 접근 불가
        cookie.setSecure(true); // HTTPS에서만 전송
        cookie.setPath("/"); // 모든 경로에서 쿠키 사용
        cookie.setMaxAge(60 * 60 * 24); // 쿠키 유효기간은 24시간
        // 응답에 쿠키 추가
        response.addCookie(cookie);

        // 인증 객체 생성 및 SecurityContext 등록 (핵심!)
        // UsernamePasswordAuthenticationToken = 신분 확인서
        // 1번 자리 email = 주체, 2번 자리 null = 암호, 3번 자리 List.of() = 권한
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        // SecurityContextHolder 속 현재 스레드에 authentication 저장
        // 이로서 시큐리티는 사용자를 로그인 상태로 인식함
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 인증 완료 메시지 출력 -> 서비스 홈페이지로 리다이렉트(쿠키에 토큰값을 저장)
        return ResponseEntity.ok(email + "님, 인증에 성공했습니다. 이제 로그인 상태입니다.");
    }


}
