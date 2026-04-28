package e_one_dot.backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MyCosmeticsResponseDTO {
    private Long id;
    private String name;
    private String brand;
    private String category;
    private String subCategory;
    /*private int price;*/
    private String feature;
    private String memo;
    private String imgUrl;
    private String captureUrl;
    LocalDateTime createdAt;
}
