package e_one_dot.backend.dto.wishCosmetics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class WishCosmeticsResponse {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDetailDto {
        private Long wishCosmeticsId;
        private String productImageUrl;
        private String captureImageUrl;
    }
}
