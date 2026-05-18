package e_one_dot.backend.controller;
import java.util.List;
import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.CustomUserDetails;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
import e_one_dot.backend.dto.MyCosmeticsResponseDTO;
import e_one_dot.backend.service.MagicLinkService;
import e_one_dot.backend.service.MemberService;
import e_one_dot.backend.service.MyCosmeticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "MyCosmetics", description = "마이 화장품 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/my-cosmetics")
public class MyCosmeticsController {
    private final MyCosmeticsService myCosmeticsService;
    private final MemberService memberService;

    /**
     * [V2] 내 화장품 일괄 등록 (네이버 이미지 vs 직접 업로드 이미지 구분)
     */
    @PostMapping(/*value = "/v2", */consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "application/json; charset=UTF-8")
    public ApiResponseDTO<List<Long>> register(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestPart(value = "captureImages") List<MultipartFile> captureImages,
            @RequestPart(value = "directImages", required = false) List<MultipartFile> directImages, // 직접 업로드 이미지 추가
            @RequestPart(value = "request") @Valid MyCosmeticsRequestDTO.MyCosmeticsListRequestDtoV2 requestDto) { // V2용 DTO 사용

        String email = userDetails.getUsername();
        System.out.println("컨트롤러 V2 넘어온 이메일 값: [" + email + "]");

        // 토큰에서 추출한 이메일로 실제 DB의 Member 엔티티 조회
        Member member = memberService.findByEmail(email);

        // 서비스의 V2 일괄 등록 메서드 호출
        List<Long> savedIds = myCosmeticsService.registerListV2(
                member,
                captureImages,
                directImages,
                requestDto.cosmetics()
        );

        return ApiResponseDTO.onSuccess(savedIds);
    }

    /**
     * 내 화장품 단일 직접 등록 API
     */
    @PostMapping(value = "/direct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<Long> registerDirect(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestPart(value = "directImage") MultipartFile directImage,
            @RequestPart(value = "captureImage", required = false) MultipartFile captureImage,
            @RequestPart(value = "request") MyCosmeticsRequestDTO.CreateDetailDtoV2 request) {

        Member member = memberService.findByEmail(userDetails.getUsername());

        Long cosmeticId = myCosmeticsService.registerDirect(
                member, directImage, captureImage, request);

        return ApiResponseDTO.onSuccess(cosmeticId);
    }


    /**
     * 내 화장품 목록 조회(검색/필터)
     * 기능이 줄어든 만큼 리팩토링 필요
     * */
    @GetMapping
    public ApiResponseDTO<Slice<MyCosmeticsResponseDTO>> searchMyCosmetics(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(value = "keyword", required = false) String keyword, // 검색
            @RequestParam(value = "category", required = false) String category, // 필터링
            @RequestParam(value = "subCategory", required = false) String subCategory, // 필터링
            @RequestParam(value = "lastId", required = false) Long lastId, // 스크롤
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "sort", required = false, defaultValue = "desc") String sort // 정렬
    ) {
        String email = userDetails.getUsername();
        Member member = memberService.findByEmail(email);

        // 서비스 호출 (검색 조건들과 함께)
        Slice<MyCosmeticsResponseDTO> response = myCosmeticsService.searchMyCosmetics(
                member, keyword, category, subCategory, lastId, size, sort);

        return ApiResponseDTO.onSuccess(response);
    }

    // 내 화장품 디테일 요청 api
    @GetMapping("/{cosmeticId}")
    public ApiResponseDTO getCosmeticDetail(@PathVariable("cosmeticId") Long  id, @AuthenticationPrincipal CustomUserDetails userDetails) {

        String email = userDetails.getUsername();

        Member member = memberService.findByEmail(email);

        var response = myCosmeticsService.getCosmeticDetail(id, member);

        return ApiResponseDTO.onSuccess(response) ;

    }

    /**
     * 내 화장품 수정 API
     */
    @PatchMapping(value = "/{cosmeticId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<Long> updateMyCosmetic(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cosmeticId") Long id,
            @RequestPart(value = "directImage", required = false) MultipartFile directImage,
            @RequestPart(value = "captureImage", required = false) MultipartFile captureImage,
            @RequestPart(value = "request") MyCosmeticsRequestDTO.UpdateDto request) {

        Member member = memberService.findByEmail(userDetails.getUsername());

        // 서비스 호출 (단일 수정이므로 단일 파일로 전달)
        Long updatedId = myCosmeticsService.updateMyCosmetic(
                member, id, directImage, captureImage, request);

        return ApiResponseDTO.onSuccess(updatedId);
    }

    /**
     * 내 화장품 다중 삭제 API
     */
    @DeleteMapping
    public ApiResponseDTO<String> deleteMyCosmetics(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody MyCosmeticsRequestDTO.DeleteDto request) {

        Member member = memberService.findByEmail(userDetails.getUsername());

        myCosmeticsService.deleteMyCosmetics(member, request);

        return ApiResponseDTO.onSuccess("성공적으로 삭제되었습니다.");
    }
}
