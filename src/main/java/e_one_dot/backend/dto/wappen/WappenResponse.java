package e_one_dot.backend.dto.wappen;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class WappenResponse {
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WappenListDto {
        Boolean hasNext;
        List<WappenDto> wappens;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(name = "WappenUrlDto")  //다른 WappenDto와 이름이 동일해서 충돌나서 스웨거 명세서가 이상하게 나온거임
    public static class WappenDto {
        @JsonProperty("wappenId")
        Long wappenId;
        @JsonProperty("imageUrl")
        String imageUrl;
    }
}
