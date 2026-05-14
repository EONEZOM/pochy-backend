package e_one_dot.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.List;

public class PouchRequestDTO {

    @Getter
    public static class AddItemListDto {
        private Long pouchId; // 어떤 파우치에 담을지 (공통)
        private List<PouchItemDto> items;
    }

    @Getter
    public static class PouchItemDto {
        private Long myCosmeticId;  // 내 화장품 id
        private Long wappenId;
        @NotNull(message = "파우치 ID는 필수입니다.")
        private Long pouchId;       // 파우치 id
        private String content;     // 조합의 화장품 설명
        private Double XPoint;      // x좌표
        private Double YPoint;      // y좌표
        private Integer zIndex;     // 겹칠 때 순서
    }
}
