package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsRequest;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsResponse;
import e_one_dot.backend.service.WishCosmeticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "WishCosmetics", description = "위시 리스트 화장품 API")
@RestController
@RequestMapping("/api/wish-cosmetics")
@RequiredArgsConstructor
public class WishCosmeticsController {

    private final WishCosmeticsService wishCosmeticsService;

    /**
     * 위시 화장품 등록 - 여러 개 가능  
     */
    @Operation(
            summary = "위시 화장품 스캔 등록",
            description = "스캔한 여러 개의 위시 화장품과 캡처 이미지를 저장합니다."
    )
    @PostMapping
    public ApiResponseDTO<List<WishCosmeticsResponse.CreateDetailDto>> createWishCosmetics(
                                   @AuthUser Member member,
                                   @RequestPart List<MultipartFile> captureImages,
                                   @RequestPart List<WishCosmeticsRequest.CreateDetailDto> request) {
        return ApiResponseDTO.onSuccess(wishCosmeticsService.createWishCosmetics(member, captureImages, request));
    }

    /**
     * 위시 화장품 등록 V2
     */
    @Operation(
            summary = "위시 화장품 스캔 등록 - 수정한 버전",
            description = "스캔한 여러 개의 위시 화장품과 캡처 이미지를 저장합니다. 이미지 하나에 여러 화장품 스캔 등록과 상품 사진 직접 등록이 가능한 버전입니다.")
    @PostMapping(value = "/v2", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<List<WishCosmeticsResponse.CreateDetailDto>> createWishCosmeticsV2(
            @AuthUser Member member,
            @Parameter(description = "캡처 이미지 파일 리스트")
            @RequestPart List<MultipartFile> captureImages,
            @Parameter(description = "네이버 대신 직접 첨부한 상품 이미지 파일 리스트")
            @RequestPart(required = false) List<MultipartFile> directImages,
            @Parameter(description = "type은 NAVER/DIRECT, NAVER일 경우 naverImageUrl, DIRECT일 경우 directImageIndex 필요")
            @RequestPart @Valid List<WishCosmeticsRequest.CreateDetailDtoV2> request) {
        return ApiResponseDTO.onSuccess(wishCosmeticsService.createWishCosmeticsV2(member, captureImages, directImages, request));
    }

    /**
     * 위시 화장품 직접 등록
     */
    @Operation(
            summary = "위시 화장품 직접 등록",
            description = "위시 화장품을 직접 등록합니다."
    )
    @PostMapping(value = "/direct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<WishCosmeticsResponse.CreateDetailDto> createWishCosmeticsDirect(
            @AuthUser Member member,
            @Parameter(description = "사용자가 직접 등록한 이미지 파일이 존재한다면 여기에 담아주세요")
            @RequestPart(required = false) MultipartFile productDirectImage,
            @Parameter(description = "네이버 이미지 url은 여기에 담아주세요")
            @RequestPart WishCosmeticsRequest.CreateDetailDirectDto request) {
        return ApiResponseDTO.onSuccess(wishCosmeticsService.createWishCosmeticsDirect(member, productDirectImage, request));
    }

    /**
     * 위시 화장품 목록 조회
     */
    @Operation(
            summary = "위시 화장품 목록 조회",
            description = "검색, 카테고리, 가격 필터링을 통해 위시 화장품 목록을 조회합니다. 아무 조건이 없으면 전체 목록이 조회됩니다.",
            parameters = {
                    @Parameter(name = "keyword", description = "검색 키워드"),
                    @Parameter(name = "category", description = "대분류"),
                    @Parameter(name = "subCategory", description = "소분류"),
                    @Parameter(name = "minPrice", description = "최소 가격"),
                    @Parameter(name = "maxPrice", description = "최대 가격"),
                    @Parameter(name = "lastId", description = "이전에 조회한 목록의 마지막 wishCosmeticsId(무한 스크롤 cursor 방식)"),
                    @Parameter(name = "size", description = "조회할 화장품 개수(기본값 10"),
                    @Parameter(name = "sort", description = "정렬(desc/asc 중 입력, 기본값은 desc)")
            }
    )
    @GetMapping
    public ApiResponseDTO<Slice<WishCosmeticsResponse.ReadListDto>> readWishCosmeticsList(
            @AuthUser Member member,
            @RequestParam(required = false) String keyword,  //검색 키워드
            @RequestParam(required = false) String category,  //대분류
            @RequestParam(required = false) String subCategory,  //소분류
            @RequestParam(required = false) Integer minPrice,  //가격 필터링 - 최소 가격
            @RequestParam(required = false) Integer maxPrice,  //최대 가격
            @RequestParam(required = false) Long lastId,  //커서 기반 조회
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort
            ) {

        return ApiResponseDTO.onSuccess(wishCosmeticsService.readList(member, keyword, category, subCategory, minPrice, maxPrice, lastId, size, sort));
    }

    /**
     * 위시 화장품 상세 조회
     */
    @Operation(
            summary = "위시 화장품 상세 조회",
            description = "특정 위시 화장품의 상세 정보를 조회합니다.",
            parameters = {
                    @Parameter(name = "wishCosmeticsId", description = "위시 화장품 id"),
            }
    )
    @GetMapping("/{wishCosmeticsId}")
    public ApiResponseDTO<WishCosmeticsResponse.ReadDetailDto> readWishCosmeticsDetail(@AuthUser Member member, @PathVariable Long wishCosmeticsId) {
        return ApiResponseDTO.onSuccess(wishCosmeticsService.readDetail(member, wishCosmeticsId));
    }

    /**
     * 위시 화장품 수정
     */
    @Operation(
            summary = "위시 화장품 수정",
            description = "특정 위시 화장품의 상세 정보를 수정합니다."
    )
    @PatchMapping(value = "/{wishCosmeticsId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<WishCosmeticsResponse.UpdateDto> updateWishCosmetics(
            @AuthUser Member member,
            @PathVariable Long wishCosmeticsId,
            @RequestPart(required = false) MultipartFile productDirectImage,  //상품 이미지(네이버url or 첨부)
            @RequestPart(required = false) MultipartFile captureImage,  //캡처 이미지
            @RequestPart WishCosmeticsRequest.UpdateDto request
    ) {
        return ApiResponseDTO.onSuccess(wishCosmeticsService.updateWishCosmetics(member, wishCosmeticsId, productDirectImage, captureImage, request));
    }

    /**
     * 위시 화장품 다중 삭제
     */
    @Operation(
            summary = "위시 화장품 삭제",
            description = "위시 화장품을 다중 삭제합니다."
    )
    @DeleteMapping
    public ApiResponseDTO<String> deleteWishCosmetics(@AuthUser Member member, @RequestBody @Valid WishCosmeticsRequest.DeleteDto request) {
        wishCosmeticsService.deleteWishCosmetics(member, request);
        return ApiResponseDTO.onSuccess("위시 화장품 삭제 성공");
    }
}
