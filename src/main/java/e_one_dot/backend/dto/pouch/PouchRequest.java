package e_one_dot.backend.dto.pouch;

import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.dto.WappenRequestDTO;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class PouchRequest {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PouchUpdateDto {
        String theme;
        List<CosmeticsDto> cosmeticList;
        List<WappenDto> wappenList;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CosmeticsDto {
        Long cosmeticId;
        String memo;
        Double xpoint;
        Double ypoint;
        Integer zindex;
        Double size;
        Double rotationAngle;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WappenDto {
        Long wappenId;
        Double xpoint;
        Double ypoint;
        Integer zindex;
        Double size;
        Double rotationAngle;
    }

    @Getter
    public static class CombinedAddDto {
        String pouchName;
        private PouchRequestDTO.AddCosmeticListDto cosmeticList;
        private WappenRequestDTO.AddWappenListDto wappenList;
    }
}
