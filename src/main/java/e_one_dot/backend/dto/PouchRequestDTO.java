package e_one_dot.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class PouchRequestDTO {

    @Getter
    public static class AddCosmeticListDto {
        private Long pouchId; // 어떤 파우치에 담을지 (공통)
        private List<AddCosmeticDetailDto> items;
    }

    @Getter
    @Setter
    public static class AddCosmeticDetailDto {
        private Long myCosmeticId; // 기존 등록된 화장품을 가져오는 경우

        private String memo;        // 메모

        @JsonProperty("xPoint")
        private Double xPoint;      // x좌표
        @JsonProperty("yPoint")
        private Double yPoint;      // y좌표
        @JsonProperty("zIndex")
        private Integer zIndex;     // 겹칠 때 순서
    }
}
