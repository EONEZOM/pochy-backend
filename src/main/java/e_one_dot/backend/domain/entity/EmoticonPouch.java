package e_one_dot.backend.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        //유니크 제약
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_member_pouch_type",
                        columnNames = {"member_id", "pouch_id", "type"}
                )
        }
)
public class EmoticonPouch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "emoticon_pouch_id")
    private Long id;

    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pouch_id")
    private Pouch pouch;
}
