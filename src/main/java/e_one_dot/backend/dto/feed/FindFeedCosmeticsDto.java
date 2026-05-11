package e_one_dot.backend.dto.feed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindFeedCosmeticsDto {
    private Long cosmeticId;
    private String productImageUrl;
    private String name;
    private String brand;
    private String memo;
    private String category;
    private String subCategory;  //API에서 필터링 제공 안해도 될 것 같음(프론트에서 필터링. 네트워크 안타니까 성능이 더 좋을듯) 파우치 내엔 화장품 개수가 적을테니까

    //네이버 이미지인지, 직접 등록한 이미지인지에 따라 url 수정
    public void setUrl(String url) {
        this.productImageUrl = url;
    }
}
