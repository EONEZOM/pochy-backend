package e_one_dot.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

public class WappenRequestDTO {
    @Getter
    public static class AddWappenListDto {
        private Long pouchId;
        private List<WappenItemDto> items;
    }

    @Getter
    public static class WappenItemDto {
        private Long wappenId;

        @JsonProperty("xPoint")
        private Double xPoint;

        @JsonProperty("yPoint")
        private Double yPoint;

        @JsonProperty("zIndex")
        private Integer zIndex;
    }
}
