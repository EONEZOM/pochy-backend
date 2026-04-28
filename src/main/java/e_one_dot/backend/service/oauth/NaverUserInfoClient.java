package e_one_dot.backend.service.oauth;

import e_one_dot.backend.dto.oauth.NaverResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;


/**
 * 네이버 유저 정보 조회(닉네임, 이메일, 프로필 이미지)
 */
@FeignClient(name = "naverUserInfoClient", url = "https://openapi.naver.com")
public interface NaverUserInfoClient {

    @GetMapping("/v1/nid/me")
    NaverResponseDto.UserInfo getUserInfo(
            @RequestHeader("Authorization") String authorization
    );
}
