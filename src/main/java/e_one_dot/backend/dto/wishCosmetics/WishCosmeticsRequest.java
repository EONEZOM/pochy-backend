package e_one_dot.backend.dto.wishCosmetics;

import e_one_dot.backend.dto.wishCosmetics.customValid.ValidProductImage;
import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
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
        @NotNull
        private Integer captureImageIndex;  //화장품과 캡처 이미지 파일 매핑 정보 (0부터)
        @NotNull
        @Valid
        private ProductImage productImage;  //상품 이미지
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ValidProductImage  //커스텀 유효성 검사
    public static class ProductImage {

        @NotNull
        private Type type;  //NAVER or DIRECT
        private String naverImageUrl;  //네이버 쇼핑몰 상품 사진은 url로 저장
        private Integer directImageIndex;  //첨부 사진 매핑 정보 -> 없으면 null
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

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    //위시 화장품 수정 dto
    public static class UpdateDto {

        private String name;
        private String brand;
        private String category;
        private String subCategory;
        private int price;
        private String feature;
        private String memo;
        private String naverImageUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    //위시 화장품 삭제 dto
    public static class DeleteDto {
        @NotEmpty(message = "삭제할 위시 화장품을 선택해주세요")
        private List<Long> wishCosmeticsIds;
    }
}
