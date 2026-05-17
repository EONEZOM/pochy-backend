package e_one_dot.backend.service.oauth;

import e_one_dot.backend.dto.oauth.NaverResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 네이버 로그인 연동 해제
 */
@FeignClient(name = "naverUnlinkClient", url = "https://nid.naver.com")
public interface NaverUnlinkClient {

    @PostMapping("/oauth2.0/token")
    NaverResponseDto.UnlinkDto unlink(
            @RequestParam("client_id") String clientId,
            @RequestParam("client_secret") String clientSecret,
            @RequestParam("access_token") String accessToken,
            @RequestParam("grant_type") String grantType
    );
}
