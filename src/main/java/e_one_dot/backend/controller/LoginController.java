package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.MemberAuthResponse;
import e_one_dot.backend.service.MagicLinkService;
import e_one_dot.backend.service.MemberService;
import jakarta.servlet.http.Cookie;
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
    private final MemberService memberService;

    // ResponseEntity는 HTTP 응답(Response)의 세 가지 핵심 요소를 개발자가 직접 설정할 수 있게 해주는 클래스
    @PostMapping("/magic-link")
    public ApiResponseDTO requestMagicLink(@RequestParam("email") String email){
        magicLinkService.sendMagicLink(email);
        return ApiResponseDTO.onSuccess("매직 링크가 발송되었습니다."); //ok() : 200으로 처리 후 파라미터로 body 메시지 전달
    }

    // 쿠키에 로그인 토큰 저장
    @GetMapping("/verify-magic-link")
    public ApiResponseDTO verifyMagicLink(@RequestParam("token") String token, HttpServletResponse response){
//        // 서비스 호출하여 이메일 추출
//        String email = magicLinkService.verifyMagicLink(token);
//
//        // 재 로그인용 토큰 생성
//        String accessToken = magicLinkService.createAccessToken(email);

        // MemberService를 통해 인증 및 가입 처리
        MemberAuthResponse authResponse = memberService.verifyAndRegister(token);

        // 쿠키에 서비스용 토큰 저장
        Cookie cookie = new Cookie("ACCESS_TOKEN", authResponse.getAccessToken());
        cookie.setHttpOnly(true); // JS에서 접근 불가
        cookie.setSecure(true); // HTTPS에서만 전송
        cookie.setPath("/"); // 모든 경로에서 쿠키 사용
        cookie.setMaxAge(60 * 60 * 168); // 쿠키 유효기간은 일주일
        // 응답에 쿠키 추가
        response.addCookie(cookie);

        // 인증 객체 생성 및 SecurityContext 등록 (현재 요청 스레드에서 로그인 상태 유지)
        // GUEST인지 USER인지에 따라 권한을 유동적으로 부여하는 것이 좋다.
        String role = authResponse.isNewMember() ? "ROLE_GUEST" : "ROLE_USER";
        // UsernamePasswordAuthenticationToken = 신분 확인서
        // 1번 자리 email = 주체, 2번 자리 null = 암호, 3번 자리 List.of() = 권한
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(authResponse.getEmail(), null, List.of(new SimpleGrantedAuthority(role)));

        // SecurityContextHolder 속 현재 스레드에 authentication 저장
        // 이로서 시큐리티는 사용자를 로그인 상태로 인식함
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 인증 완료 메시지 출력 -> 서비스 홈페이지로 리다이렉트(쿠키에 토큰값을 저장)
        return ApiResponseDTO.onSuccess(authResponse);
    }


}
