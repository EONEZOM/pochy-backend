package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.oauth.OAuthResponseDto;
import e_one_dot.backend.service.OAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "OAuth", description = "소셜 로그인 API")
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
            summary = "state 발급 API",
            description = "state와 네이버 로그인 URL을 발급 받는 API입니다. 응답으로 오는 URL로 네이버 로그인을 할 수 있습니다. 로그인 후, 네이버 측에서 받은 code로 네이버 로그인 등록 API를 호출해주세요.")
    public ApiResponseDTO<OAuthResponseDto.NaverLoginUrl> getState() {
        return ApiResponseDTO.onSuccess(oAuthService.getStateAndURL());
    }

    /**
     * 네이버 로그인
     */
    @GetMapping
    @Operation(
            summary = "네이버 로그인 등록 API",
            description = "첫 로그인 시에는 회원을 등록하며, 액세스 토큰을 반환합니다. 이 API 호출하기 전에 네이버 state 발급 API를 먼저 호출해야 합니다.",
            parameters = {
                    @Parameter(name = "code", description = "네이버 로그인 시 발급받은 code"),
                    @Parameter(name = "state", description = "state 발급 API로 받은 state"),
            }
    )
    public ApiResponseDTO<OAuthResponseDto.TokenDto> naverLogin(
            @RequestParam String code,
            @RequestParam String state,
            HttpServletResponse response) {
        return ApiResponseDTO.onSuccess(oAuthService.naverLogin(code, state, response));
    }
}
