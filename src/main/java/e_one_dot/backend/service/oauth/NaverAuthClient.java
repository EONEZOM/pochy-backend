package e_one_dot.backend.service.oauth;

import e_one_dot.backend.dto.oauth.NaverResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 네이버 액세스 토큰 발급 요청
 */
@FeignClient(name = "naverAuthClient", url = "https://nid.naver.com")
public interface NaverAuthClient {

    @PostMapping("/oauth2.0/token")
    NaverResponseDto.Token getAccessToken(
            @RequestParam("client_id") String clientId,
            @RequestParam("client_secret") String clientSecret,
            @RequestParam("grant_type") String grantType,
            @RequestParam("code") String code,
            @RequestParam("state") String state
    );

}
