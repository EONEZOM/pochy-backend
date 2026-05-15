package e_one_dot.backend.dto.wishCosmetics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class PouchResponseDTO {

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchItemDetailDto {
        private Long id;              // my_cosmetics_pouch의 PK
        private String content;
        private Double xPoint;
        private Double yPoint;
        private Integer zIndex;
        private Long myCosmeticId;    // 화장품일 경우 ID
        private Long wappenId;        // 와펜일 경우 ID
    }

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchDetailDto {
        private Long pouchId;
        private List cosmetics;
        private String name;
        private List<PouchItemDetailDto> items;
    }
}
