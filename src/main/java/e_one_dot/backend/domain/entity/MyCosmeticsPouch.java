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
public class MyCosmeticsPouch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JoinColumn(name = "my_cosmetics_pouch_id")
    private Long id;

    private String content;

    private Double xPoint;

    private Double yPoint;

    private Integer zIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pouch_id")
    private Pouch pouch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "my_cosmetics_id")
    private MyCosmetics myCosmetics;
}
