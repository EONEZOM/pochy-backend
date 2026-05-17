package e_one_dot.backend.service.oauth;

import e_one_dot.backend.dto.oauth.NaverResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 네이버 토큰 재발급
 */
@FeignClient(name = "naverReissueClient", url = "https://nid.naver.com")
public interface NaverReissueClient {

    @PostMapping("/oauth2.0/token")
    NaverResponseDto.ReissueDto reissue(
            @RequestParam("grant_type") String grantType,
            @RequestParam("client_id") String clientId,
            @RequestParam("client_secret") String clientSecret,
            @RequestParam("refresh_token") String refreshToken
    );
}
