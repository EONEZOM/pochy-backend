package e_one_dot.backend.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class MyCosmeticsPouch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content; // 조합 내 화장품 설명

    private Double xPoint;

    private Double yPoint;

    private Integer zIndex;

    private Double size;
    private Double rotationAngle;

    private String name;
    private String brand;
    private String category;
    private String subCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pouch_id")
    private Pouch pouch; // 파우치 id

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "my_cosmetics_id")
    private MyCosmetics myCosmetics; // 내 화장품 id
}
