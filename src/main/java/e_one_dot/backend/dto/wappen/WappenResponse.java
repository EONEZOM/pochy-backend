package e_one_dot.backend.dto.wappen;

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
        boolean hasNext;
        List<WappenDto> wappens;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WappenDto {
        Long wappenId;
        String imageUrl;
    }
}
