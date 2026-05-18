package e_one_dot.backend.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class WappenPouch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wappen_pouch_id")
    private Long id;

    private Double xPoint;
    private Double yPoint;
    private Integer zIndex;
    private Double size;
    private Double rotationAngle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pouch_id", nullable = false)
    private Pouch pouch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wappen_id", nullable = false)
    private Wappen wappen;
}
