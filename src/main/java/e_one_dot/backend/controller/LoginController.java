package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.common.auth.JwtTokenProvider;
import e_one_dot.backend.dto.MemberAuthResponse;
import e_one_dot.backend.dto.TokenDto;
import e_one_dot.backend.service.MagicLinkService;
import e_one_dot.backend.service.MemberService;
import e_one_dot.backend.service.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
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
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;

    // ResponseEntity는 HTTP 응답(Response)의 세 가지 핵심 요소를 개발자가 직접 설정할 수 있게 해주는 클래스
    @PostMapping("/magic-link")
    public ApiResponseDTO requestMagicLink(@RequestParam("email") String email){
        magicLinkService.sendMagicLink(email);
        return ApiResponseDTO.onSuccess("매직 링크가 발송되었습니다."); //ok() : 200으로 처리 후 파라미터로 body 메시지 전달
    }

    // 쿠키에 로그인 토큰 저장
    @GetMapping("/verify-magic-link")
    public ApiResponseDTO<MemberAuthResponse> verifyMagicLink(@RequestParam("token") String token, HttpServletResponse response){
//        // 서비스 호출하여 이메일 추출
//        String email = magicLinkService.verifyMagicLink(token);
//
//        // 재 로그인용 토큰 생성
//        String accessToken = magicLinkService.createAccessToken(email);

        // MemberService를 통해 인증 및 가입 처리
        MemberAuthResponse authResponse = memberService.verifyAndRegister(token);

        // 쿠키에 서비스용 토큰 저장
        /*Cookie accessCookie = new Cookie("ACCESS_TOKEN", authResponse.getAccessToken());
        accessCookie.setHttpOnly(true); // JS에서 접근 불가
        accessCookie.setSecure(true); // HTTPS에서만 전송
        accessCookie.setPath("/"); // 모든 경로에서 쿠키 사용
        accessCookie.setMaxAge(60 * 60 * 1); // 쿠키 유효시간은 1시간
        // 응답에 쿠키 추가
        response.addCookie(accessCookie);*/

        Cookie refreshCookie = new Cookie("REFRESH_TOKEN", authResponse.getRefreshToken());
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(60 * 60 * 24 * 30); // 30일
        response.addCookie(refreshCookie);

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

    // 쿠키에 담긴 REFRESH_TOKEN을 들고 서버에 '새 엑세스 토큰'을 요청하기 위함
    @PostMapping("/reissue")
    public ApiResponseDTO<TokenDto> reissue(@CookieValue(name = "REFRESH_TOKEN", required = false) String refreshToken,
                                            HttpServletResponse response){

        if (refreshToken == null) {
            throw new BusinessBaseException(ErrorCode.MEMBER_JWT_TOKEN_INVALID);
        }

        // Refresh Token 유효성 검증 (JwtTokenprovider 활용)
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessBaseException(ErrorCode.MEMBER_JWT_TOKEN_INVALID);
        }

        // 토큰에서 이메일 추출
        String email = jwtTokenProvider.getMemberPK(refreshToken);

        // Redis에 저장된 토큰과 일치하는지 확인
        String savedToken = refreshTokenService.getRefreshToken(email);
        if (savedToken == null || !savedToken.equals(refreshToken)) {
            throw new BusinessBaseException(ErrorCode.MEMBER_JWT_TOKEN_INVALID);
        }

        // 새로운 Access Token 생성
        String newAccessToken = jwtTokenProvider.createToken(email);

        /*// 새로운 Access Token을 쿠키에 갱신
        Cookie accessCookie = new Cookie("ACCESS_TOKEN", newAccessToken);
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(60 * 60);
        response.addCookie(accessCookie);*/

        return ApiResponseDTO.onSuccess(TokenDto.builder().accessToken(newAccessToken).build());
    }

    @PostMapping("/logout")
    public ApiResponseDTO logout(HttpServletResponse response) {
        // 1. 현재 로그인된 사용자의 정보를 SecurityContext에서 가져옴
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof String email) {
            // 2. Redis에서 해당 사용자의 Refresh Token 삭제
            // refreshTokenService에 delete 메서드를 추가해야 합니다 (아래 2번 참고)
            refreshTokenService.deleteRefreshToken(email);
        }

        // 3. 클라이언트 쿠키 삭제 (MaxAge를 0으로 설정하여 만료시킴)
        deleteCookie(response, "ACCESS_TOKEN");
        deleteCookie(response, "REFRESH_TOKEN");

        // 4. SecurityContext 초기화
        SecurityContextHolder.clearContext();

        return ApiResponseDTO.onSuccess("로그아웃 되었습니다.");
    }

    // 쿠키 삭제를 위한 헬퍼 메서드
    private void deleteCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, null);
        cookie.setPath("/");
        cookie.setMaxAge(0); // 즉시 만료
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

}
