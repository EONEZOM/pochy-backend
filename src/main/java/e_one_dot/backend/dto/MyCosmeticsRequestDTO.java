package e_one_dot.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MyCosmeticsRequestDTO {
    private String name;
    private String brand;
    private String category;
    private String subCategory;
    /*private int price;*/
    private String feature;
    private String memo;
    private String imgUrl;
    private String captureUrl;

    public record MyCosmeticsListRequestDTO(
            List<MyCosmeticsRequestDTO> cosmetics
    ) {}
}


