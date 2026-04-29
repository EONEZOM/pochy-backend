package e_one_dot.backend.dto.wishCosmetics;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class WishCosmeticsRequest {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDetailDto {

        private String name;
        private String brand;
        private String category;
        private String subCategory;
        private int price;
        private String feature;
        private String memo;
        private String productImageUrl;  //네이버 쇼핑몰 상품 사진은 url로 저장
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDetailDtoV2 {

        private String name;
        private String brand;
        private String category;
        private String subCategory;
        private int price;
        private String feature;
        private String memo;
        private String productImageUrl;  //네이버 쇼핑몰 상품 사진은 url로 저장
        private int fileIndex;  //화장품과 캡처 이미지 파일 매핑 정보
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDetailDirectDto {

        private String name;
        private String brand;
        private String category;
        private String subCategory;
        private int price;
        private String feature;
        private String memo;
        private String naverImageUrl;
    }
}
