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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/my-cosmetics")
public class MyCosmeticsController {
    private final MyCosmeticsService myCosmeticsService;
    private final MemberService memberService;

    /**
     * [V2] 내 화장품 일괄 등록 (네이버 이미지 vs 직접 업로드 이미지 구분)
     */
    @PostMapping(/*value = "/v2", */consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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
    * 내 화장품 일괄 등록
    * */
    /*@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<List<Long>> register(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestPart(value = "captureImages") List<MultipartFile> captureImages,
            @RequestPart(value = "data") MyCosmeticsRequestDTO.MyCosmeticsListRequestDTO requestDto) {
           *//* @RequestPart(value = "data")
            @io.swagger.v3.oas.annotations.Parameter(
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE
                    )
            ) List<MyCosmeticsRequestDTO> dtos) {*//*

        String email = userDetails.getUsername();

        // 로그를 찍어서 principal에 실제 어떤 값이 들어오는지 확인합니다.
        *//*System.out.println("현재 로그인된 Principal: " + principal);*//*
        System.out.println("컨트롤러로 넘어온 이메일 값: [" + email + "]");

        // 토큰에서 추출한 이메일로 실제 DB의 Member 엔티티 조회
        Member member = memberService.findByEmail(email);

        // 서비스의 일괄 등록 메서드 호출
        List<Long> savedIds = myCosmeticsService.registerList(member, captureImages, requestDto.cosmetics());

        return ApiResponseDTO.onSuccess(savedIds);
    }*/

    /**
     * 내 화장품 목록 조회(검색/필터)
     * */
    @GetMapping
    public ApiResponseDTO<Slice<MyCosmeticsResponseDTO>> searchMyCosmetics(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "subCategory", required = false) String subCategory,
            @RequestParam(value = "lastId", required = false) Long lastId,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "sort", required = false, defaultValue = "desc") String sort
    ) {
        String email = userDetails.getUsername();
        Member member = memberService.findByEmail(email);

        // 서비스 호출 (검색 조건들과 함께)
        Slice<MyCosmeticsResponseDTO> response = myCosmeticsService.searchMyCosmetics(
                member, keyword, category, subCategory, lastId, size, sort);

        // 서비스에서 해당 멤버의 화장품 DTO 리스트를 가져옴
        // var responseList = myCosmeticsService.searchMyCosmetics(member);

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
}
