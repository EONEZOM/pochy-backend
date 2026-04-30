package e_one_dot.backend.domain.entity;

import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsRequest;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsResponse;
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
public class WishCosmetics extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wish_cosmetics_id")
    private Long id;

    private String name;

    private String brand;

    private String category;

    private String subCategory;

    private int price;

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

    public void updateWishCosmetics(WishCosmeticsRequest.UpdateDto request, String imgUrl, String captureUrl) {
        this.name = request.getName();
        this.brand = request.getBrand();
        this.category = request.getCategory();
        this.subCategory = request.getSubCategory();
        this.price = request.getPrice();
        this.feature = request.getFeature();
        this.memo = request.getMemo();
        if (imgUrl != null) {
            this.imgUrl = imgUrl;
        }
        if (captureUrl != null) {
            this.captureUrl = captureUrl;
        }
    }
}
