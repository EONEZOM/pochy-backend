package e_one_dot.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
    private String feature;
    private String memo;
    private String imgUrl;
    private String captureUrl;

    public record MyCosmeticsListRequestDTO(
            List<MyCosmeticsRequestDTO> cosmetics
    ) {}

    /**
     * V2 등록용 DTO (리스트 구조)
     */
    public record CreateDetailDtoV2(
            @JsonProperty("name")
            String name,
            @JsonProperty("brand")
            String brand,
            @JsonProperty("category")
            String category,
            @JsonProperty("subCategory")
            String subCategory,
            @JsonProperty("feature")
            String feature,
            @JsonProperty("memo")
            String memo,
            @JsonProperty("naverImageUrl")
            String naverImageUrl,     // 네이버에서 가져온 이미지 경로가 있을 경우
            @JsonProperty("directImageIndex")
            Integer directImageIndex, // 직접 업로드한 이미지 리스트(MultipartFile)의 인덱스
            @JsonProperty("captureImageIndex")
            Integer captureImageIndex,
            @JsonProperty("type")
            String type               // "NAVER" 또는 "DIRECT" 구분용
    ) {
    }

    /**
     * 수정용 DTO
     */
    public record UpdateDto(
            String name,
            String brand,
            String category,
            String subCategory,
            String feature,
            String memo,
            @JsonProperty("naverImageUrl")
            String naverImageUrl,     // 네이버에서 가져온 이미지 경로가 있을 경우
            @JsonProperty("directImageIndex")
            Integer directImageIndex, // 직접 업로드한 이미지 리스트(MultipartFile)의 인덱스
            @JsonProperty("captureImageIndex")
            Integer captureImageIndex
    ) {}

    public record MyCosmeticsListRequestDtoV2(
            List<CreateDetailDtoV2> cosmetics
    ) {}

    public record DeleteDto(
            List<Long> ids
    ) {}
}


