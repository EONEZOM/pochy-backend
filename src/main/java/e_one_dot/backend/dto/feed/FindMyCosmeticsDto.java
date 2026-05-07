package e_one_dot.backend.dto.feed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindMyCosmeticsDto {
    private String productImageUrl;
    private String content;
    private Double xPoint;
    private Double yPoint;
    private Integer zIndex;
}
