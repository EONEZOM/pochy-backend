package e_one_dot.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class MemberDto {
    private Long member_id;
    private String email;
    private String role;

    // 닉네임 수정용 DTO(내부 클래스)
    @Getter @Setter @ToString
    public static class NicknameRequest {
        @NotBlank(message = "닉네임은 공백일 수 없습니다.")
        @Size(min = 2, max = 10, message = "닉네임은 2~10자 사이여야 합니다.")
        private String nickname;
    }
}
