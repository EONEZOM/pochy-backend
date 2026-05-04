package e_one_dot.backend.domain.entity;

import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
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
public class MyCosmetics extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "my_cosmetics_id")
    private Long id;

    private String name;

    private String brand;

    private String category;

    private String subCategory;

    @Column(columnDefinition = "TEXT")
    private String feature;

    @Column(columnDefinition = "TEXT")
    private String memo;

    @Column(columnDefinition = "TEXT")
    private String imgUrl;

    @Column(columnDefinition = "TEXT")
    private String captureUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    public void updateMyCosmetics(MyCosmeticsRequestDTO request, String imgUrl, String captureUrl) {
        this.name = request.getName();
        this.brand = request.getBrand();
        this.category = request.getCategory();
        this.subCategory = request.getSubCategory();
        this.feature = request.getFeature();
        this.memo = request.getMemo();

        // 이미지는 새로운 파일이 들어왔을 때만 교체하도록 방어 로직을 넣는 것이 좋습니다.
        if (imgUrl != null && !imgUrl.isEmpty()) {
            this.imgUrl = imgUrl;
        }
        if (captureUrl != null && !captureUrl.isEmpty()) {
            this.captureUrl = captureUrl;
        }
    }

}
