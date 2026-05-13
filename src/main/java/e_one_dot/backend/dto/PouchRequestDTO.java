package e_one_dot.backend.dto;

import lombok.Getter;

public class PouchRequestDTO {

    @Getter
    public static class AddCosmeticToPouchDto {
        private Long myCosmeticId;  // 내 화장품 id
        private Long pouchId;       // 파우치 id
        private String content;     // 조합의 화장품 설명
        private Double xPoint;      // x좌표
        private Double yPoint;      // y좌표
        private Integer zIndex;     // 겹칠 때 순서
    }
}
