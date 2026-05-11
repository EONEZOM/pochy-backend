package e_one_dot.backend.domain.entity;


import e_one_dot.backend.domain.enums.JoinType;
import e_one_dot.backend.domain.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.*;

import java.util.Date;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Member extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long member_id;

    // 카카오 고유 ID 저장 (Long 타입으로 넘어옵니다)
    // 소셜 로그인 아이디는 unique해야 중복 가입을 방지할 수 있습니다.
    @Column(unique = true)
    private Long socialId;

    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false, unique = true)
    private String nickname;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(columnDefinition = "TEXT")
    private String profileImgUrl;

    private boolean pushNotice;

    @Enumerated(EnumType.STRING)
    private JoinType joinType;

    @Builder.Default
    private boolean isActive = true;

    public void withdraw() {
        this.isActive = false;
    }

    public void withDrawRename(long withDrawDate) {
        this.nickname = "탈퇴한 회원-"+withDrawDate;
    }

    public void withDrawRemail(long withDrawDate) {
        this.email += "-"+withDrawDate;
    }
}
