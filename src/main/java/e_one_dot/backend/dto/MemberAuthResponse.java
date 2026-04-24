package e_one_dot.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

// 회원가입 여부 확인용 DTO
@Getter
@Builder
@AllArgsConstructor
public class MemberAuthResponse {
    private String email;
    private String nickname;
    private String accessToken; // 로그인 처리를 위한 토큰
    private String refreshToken; // 로그인 처리를 위한 토큰
    private boolean isNewMember; // 신규 유저인지 판별 (프론트에서 닉네임창 띄울지 결정)
}
