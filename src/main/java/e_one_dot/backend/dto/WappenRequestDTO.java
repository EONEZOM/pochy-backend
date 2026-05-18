package e_one_dot.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

public class WappenRequestDTO {
    @Getter
    public static class AddWappenListDto {
        //private Long pouchId;
        private List<WappenItemDto> items;
    }

    @Getter
    public static class WappenItemDto {
        private Long wappenId;
        private Double xPoint;
        private Double yPoint;
        private Integer zIndex;
    }
}
