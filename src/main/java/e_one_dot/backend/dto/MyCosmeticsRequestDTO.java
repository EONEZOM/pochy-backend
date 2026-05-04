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
            String name,
            String brand,
            String category,
            String subCategory,
            String feature,
            String memo,
            String naverImageUrl,     // 네이버에서 가져온 이미지 경로가 있을 경우
            Integer directImageIndex, // 직접 업로드한 이미지 리스트(MultipartFile)의 인덱스
            Integer captureImageIndex,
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
            String memo
    ) {}

    public record MyCosmeticsListRequestDtoV2(
            List<CreateDetailDtoV2> cosmetics
    ) {}
}


