package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.oauth.OAuthResponseDto;
import e_one_dot.backend.service.OAuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login/oauth2/naver")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oAuthService;

    /**
     * CSRF위험을 방지하기 위한 state 코드와 네이버 로그인 url 반환
     */
    @GetMapping("/url")
    @Operation(
            summary = "네이버 state 발급 API",
            description = "네이버 소셜 로그인 API 호출하기 전에 이 API를 먼저 호출하여 state와 네이버 로그인 URL을 발급 받으세요.")
    public ApiResponseDTO<OAuthResponseDto.NaverLoginUrl> getState() {
        return ApiResponseDTO.onSuccess(oAuthService.getStateAndURL());
    }

    /**
     * 네이버 로그인
     */
    @GetMapping
    @Operation(summary = "네이버 로그인 API", description = "네이버 소셜 로그인 API입니다.")
    public ApiResponseDTO<OAuthResponseDto.TokenDto> naverLogin(
            @RequestParam String code,
            @RequestParam String state,
            HttpServletResponse response) {
        return ApiResponseDTO.onSuccess(oAuthService.naverLogin(code, state, response));
    }
}
