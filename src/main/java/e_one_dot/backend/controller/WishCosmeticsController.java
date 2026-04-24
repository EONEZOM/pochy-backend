package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsRequest;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsResponse;
import e_one_dot.backend.repository.MemberRepository;
import e_one_dot.backend.service.WishCosmeticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/wish-cosmetics")
@RequiredArgsConstructor
public class WishCosmeticsController {

    private final MemberRepository memberRepository;
    private final WishCosmeticsService wishCosmeticsService;

    /**
     * 위시 화장품 저장 - 여러 개 저장 가능
     */
    @PostMapping
    public ApiResponseDTO<List<WishCosmeticsResponse.CreateDetailDto>> createWishCosmetics(
            /*Authentication auth*/@RequestPart Long memberId,
                                   @RequestPart List<MultipartFile> captureImages,
                                   @RequestPart List<WishCosmeticsRequest.CreateDetailDto> request) {
        Member member = memberRepository.findById(/*Long.valueOf(auth.getName())*/ memberId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));
        return ApiResponseDTO.onSuccess(wishCosmeticsService.createWishCosmetics(member, captureImages, request));
    }

    /**
     * 위시 화장품 목록 조회
     */
    @GetMapping
    public ApiResponseDTO<Slice<WishCosmeticsResponse.ReadListDto>> readWishCosmeticsList(
            @RequestParam Long memberId,
            @RequestParam(required = false) String keyword,  //검색 키워드
            @RequestParam(required = false) String category,  //대분류
            @RequestParam(required = false) String subCategory,  //소분류
            @RequestParam(required = false) Integer minPrice,  //가격 필터링 - 최소 가격
            @RequestParam(required = false) Integer maxPrice,  //최대 가격
            @RequestParam(required = false) Long lastId,  //커서 기반 조회
            Pageable pageable) {
        Member member = memberRepository.findById(/*Long.valueOf(auth.getName())*/ memberId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));
        return ApiResponseDTO.onSuccess(wishCosmeticsService.readList(member, keyword, category, subCategory, minPrice, maxPrice, lastId, pageable));
    }

    /**
     * 위시 화장품 상세 조회
     */
    @GetMapping("/{wishCosmeticsId}")
    public ApiResponseDTO<WishCosmeticsResponse.ReadDetailDto> readWishCosmeticsDetail(@PathVariable Long wishCosmeticsId, @RequestParam Long memberId) {
        Member member = memberRepository.findById(/*Long.valueOf(auth.getName())*/ memberId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));
        return ApiResponseDTO.onSuccess(wishCosmeticsService.readDetail(member, wishCosmeticsId));
    }
}
