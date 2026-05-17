package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.common.auth.JwtTokenProvider;
import e_one_dot.backend.dto.oauth.NaverResponseDto;
import e_one_dot.backend.dto.oauth.OAuthResponseDto;
import e_one_dot.backend.repository.MemberRepository;
import e_one_dot.backend.service.image.ProfileDefaultImageService;
import e_one_dot.backend.service.oauth.NaverAuthClient;
import e_one_dot.backend.service.oauth.NaverUserInfoClient;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OAuthService {

    private final NaverAuthClient naverAuthClient;
    private final NaverUserInfoClient naverUserInfoClient;
    private final MemberRepository memberRepository;
    private final OAuthTxService oAuthTxService;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final RedisTemplate<String, String> redisTemplate;
    private final ProfileDefaultImageService defaultImageService;

    @Value("${naver.oauth.client-id}")
    private String clientId;

    @Value("${naver.oauth.client-secret}")
    private String clientSecret;

    @Value("${naver.oauth.grant-type}")
    private String grantType;

    @Value("${naver.oauth.login-uri}")
    private String loginUrl;

    @Value("${naver.oauth.redirect-uri}")
    private String redirectUrl;

    private static final String NAVER_PREFIX = "naver:state:";
    public static final String NAVER_REFRESH = "naver:refresh:";
    private static final Long NAVER_REFRESH_DURATION = 30L;

    /**
     * 상태 코드 발급, 네이버 로그인 URL 발급
     */
    public OAuthResponseDto.NaverLoginUrl getStateAndURL() {
        // 1. state 코드 생성
        String state = UUID.randomUUID().toString();

        // 2. Redis에 state 코드 저장 (TTL 5분)
        redisTemplate.opsForValue().set(NAVER_PREFIX + state, "valid", Duration.ofMinutes(5));
        return OAuthResponseDto.NaverLoginUrl.builder()
                .url(getUrl(state))
                .build();
    }

    /**
     * 네이버 로그인
     */
    public OAuthResponseDto.TokenDto naverLogin(String code, String state, HttpServletResponse response) {
        //state 코드 검증 및 redis에서 제거
        stateCodeValidation(state);

        //액세스 토큰 요청
        NaverResponseDto.Token token = naverAuthClient.getAccessToken(
                clientId,
                clientSecret,
                grantType,
                code,
                state);

        //사용자 정보 요청
        NaverResponseDto.UserInfo userInfo = naverUserInfoClient.getUserInfo("Bearer " + token.getAccessToken());
        String email = userInfo.getResponse().getEmail();
        String nickname = userInfo.getResponse().getNickname();
        String profileImage = userInfo.getResponse().getProfileImage();
        //응답 검증
        if (!"00".equals(userInfo.getResultCode())) {
            throw new BusinessBaseException(ErrorCode.OAUTH_NAVER_API_FAIL);
        }

        //redis에 네이버 리프레시 토큰 저장
        addNaverRefreshToken(email, token.getRefreshToken(), Duration.ofDays(NAVER_REFRESH_DURATION));

        //회원 중복 검사 -> 회원가입
        if (!memberRepository.existsByEmail(email)) {  //race condition -> email 유니크 제약
            //프로필 이미지가 없거나 네이버 기본 이미지인 경우
            if (profileImage == null || profileImage.isBlank() || profileImage.equals("https://ssl.pstatic.net/static/pwe/address/img_profile.png")) {
                profileImage = defaultImageService.getRandomImage();
            }
            oAuthTxService.joinMember(email, nickname, profileImage);
        }

        //토큰 생성
        String accessToken = createToken(response, email);
        return OAuthResponseDto.TokenDto.builder()
                .accessToken(accessToken)
                .build();
    }

    //url 인코딩
    private String getUrl(String state) {
        return UriComponentsBuilder.fromUriString(loginUrl)
                .queryParam("response_type", "code")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUrl)
                .queryParam("state", state)
                .build().toString();
    }

    //토큰 생성 및 쿠키, Redis에 저장
    private String createToken(HttpServletResponse response, String email) {
        String accessToken = jwtTokenProvider.createToken(email);
        String refreshToken = jwtTokenProvider.createRefreshToken(email);

        //쿠키에 리프레시 토큰 저장
        addCookieRefreshToken(response, refreshToken);
        //Redis에 리프레시 토큰 저장 (30일)
        refreshTokenService.saveRefreshToken(email, refreshToken, 30);
        return accessToken;
    }

    //state 코드 검증 및 삭제
    private void stateCodeValidation(String state) {
        String key = NAVER_PREFIX + state;

        if (!redisTemplate.hasKey(key)) {
            throw new BusinessBaseException(ErrorCode.OAUTH_INVALID_STATE_CODE);
        }
        redisTemplate.delete(key);
    }

    //쿠키에 리프레시 토큰 저장
    private void addCookieRefreshToken(HttpServletResponse response, String token) {
        Cookie refreshCookie = new Cookie("REFRESH_TOKEN", token);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(60 * 60 * 24 * 30);  //30일
        refreshCookie.setAttribute("SameSite", "None");
        response.addCookie(refreshCookie);
    }

    //네이버 리프레시 토큰 저장
    private void addNaverRefreshToken(String email, String refreshToken, Duration ttl) {
        String key = NAVER_REFRESH + email;
        redisTemplate.opsForValue().set(key, refreshToken, ttl);
    }
}
