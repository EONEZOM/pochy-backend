package e_one_dot.backend.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Wappen extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wappen_id")
    private Long id;

    private String imageUrl;
    private String name;

    @Column(columnDefinition = "TEXT")
    private String imgUrl;
}
