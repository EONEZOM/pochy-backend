package e_one_dot.backend.dto.oauth;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class KakaoUserInfoResponseDto {
    private Long id; // 카카오가 부여한 고유 번호
    private KakaoAccount kakao_account;

    @Getter
    @NoArgsConstructor
    public static class KakaoAccount {
        private String email; // 사용자 이메일
        private Profile profile; // 프로필 정보

        @Getter
        @NoArgsConstructor
        public static class Profile {
            private String nickname; // 사용자 닉네임
            private String profile_image_url;
        }
    }
}
