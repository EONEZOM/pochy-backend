package e_one_dot.backend.domain.entity;


import e_one_dot.backend.domain.enums.JoinType;
import e_one_dot.backend.domain.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Member extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long member_id;

    private String email;

    private String nickname;

    private Role role;

    @Column(columnDefinition = "TEXT")
    private String profileImgUrl;

    private boolean pushNotice;

    private JoinType joinType;
}
