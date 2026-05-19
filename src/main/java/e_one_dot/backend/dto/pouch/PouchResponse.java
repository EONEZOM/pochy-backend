package e_one_dot.backend.dto.pouch;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class PouchResponse {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchListDto {
        long totalCount;
        List<PouchDto> pouchList;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchDto {
        Long pouchId;
        String name;
        String imageUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchUpdateDto {
        Long pouchId;
    }








    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchDetailDto {
        private Long pouchId;
        private String name;
        private String pouchImageUrl;
        private List<PouchItemDetailDto> cosmetics; // 화장품 리스트
        private List<PouchWappenDetailDto> wappens; // 와펜 리스트
    }

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchItemDetailDto {
        private Long id;
        private String name;    // 화장품 이름 추가
        private String brand;   // 브랜드 정보 등 필요 시 추가
        private String category;
        private String subCategory;
        private String feature;
        private String memo;
        private Double xPoint;
        private Double yPoint;
        private Integer zIndex;
        private Double size;
        private Double rotationAngle;
        private Long myCosmeticId;
    }

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchWappenDetailDto {
        private Long id;
        private Long wappenId;
        private Double xPoint;
        private Double yPoint;
        private Integer zIndex;
        private Double size;
        private Double rotationAngle;
    }
}
