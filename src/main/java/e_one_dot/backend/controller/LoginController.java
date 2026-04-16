package e_one_dot.backend.controller;

import e_one_dot.backend.service.MagicLinkService;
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

    @PostMapping("/magic-link")
    public ResponseEntity<String> requestMagicLink(@RequestParam String email){
        magicLinkService.sendMagicLink(email);
        return ResponseEntity.ok("매직 링크가 발송되었습니다.");
    }

    @GetMapping("/verify-magic-link")
    public ResponseEntity<String> verifyMagicLink(@RequestParam String token){
        // 1. 서비스 호출하여 이메일 추출
        String email = magicLinkService.verifyMagicLink(token);

        // 2. 인증 객체 생성 및 SecurityContext 등록 (핵심!)
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return ResponseEntity.ok(email + "님, 인증에 성공했습니다. 이제 로그인 상태입니다.");
    }


}
