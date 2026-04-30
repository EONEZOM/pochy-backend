package e_one_dot.backend.dto.wishCosmetics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class WishCosmeticsResponse {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDetailDto {
        private Long wishCosmeticsId;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadListDto {
        private Long wishCosmeticsId;
        private String brand;
        private String productName;
        private String category;
        private String subCategory;
        private String productImageUrl;
        private String captureImageUrl;
        private int price;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadDetailDto {
        private Long wishCosmeticsId;
        private String productName;
        private String brand;
        private String category;
        private String subCategory;
        private String feature;
        private String memo;
        private int price;
        private String productImageUrl;
        private String captureImageUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateDto {
        private Long wishCosmeticsId;
    }
}
