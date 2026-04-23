package e_one_dot.backend.domain.entity;


import e_one_dot.backend.domain.enums.JoinType;
import e_one_dot.backend.domain.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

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

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(columnDefinition = "TEXT")
    private String profileImgUrl;

    private boolean pushNotice;

    @Enumerated(EnumType.STRING)
    private JoinType joinType;
}
