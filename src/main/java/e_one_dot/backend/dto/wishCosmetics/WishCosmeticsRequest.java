package e_one_dot.backend.dto.wishCosmetics;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class WishCosmeticsRequest {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDetailDto {

        private String name;
        private String brand;
        private String category;
        private int price;
        private String feature;
        private String memo;
    }
}
