package e_one_dot.backend.service;

import e_one_dot.backend.dto.oauth.KakaoResponseDto;
import e_one_dot.backend.dto.oauth.KakaoUserInfoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class KakaoService {

    @Value("${kakao.client-id}")
    private String clientId;

    @Value("${kakao.client-secret}")
    private String clientSecret;

    @Value("${kakao.redirect-uri}")
    private String redirectUri;

    public String getAccessToken(String code){

        // 통신에 사용할 RestTemplate 생성
        RestTemplate rt = new RestTemplate();

        // HttpHeader 객체 생성(카카오가 요구하는 Content-type 명시)
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");

        // HttpBody 오브젝트 생성(인가 코드와 우리 앱의 정보를 담음)
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type","authorization_code");
        params.add("client_id",clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri", redirectUri);
        params.add("code", code);

        // Header와 Body를 하나의 객체로 합침
        HttpEntity<MultiValueMap<String, String>> kakaoTokenRequest = new HttpEntity<>(params,headers);

        // 카카오 서버로 POST 요청을 보내고 응답을 받음
        ResponseEntity<KakaoResponseDto> response = rt.exchange(
                "https://kauth.kakao.com/oauth/token",
                HttpMethod.POST,
                kakaoTokenRequest,
                KakaoResponseDto.class
        );

        return response.getBody().getAccess_token();
    }

    public KakaoUserInfoResponseDto getUserInfo(String accessToken) {
        RestTemplate rt = new RestTemplate();

        // 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + accessToken);
        headers.add("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");

        // 요청 객체 생성
        HttpEntity<MultiValueMap<String, String>> kakaoUserInfoRequest = new HttpEntity<>(headers);

        // 카카오 유저 정보 엔드포인트(v2/user/me)로 GET 요청 전송
        ResponseEntity<KakaoUserInfoResponseDto> response = rt.exchange(
                "https://kapi.kakao.com/v2/user/me",
                HttpMethod.GET,
                kakaoUserInfoRequest,
                KakaoUserInfoResponseDto.class
        );

        // 결과 반환
        return response.getBody();
    }
}
