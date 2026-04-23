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
                                   @RequestPart List<MultipartFile> productImages,
                                   @RequestPart List<MultipartFile> captureImages,
                                   @RequestPart List<WishCosmeticsRequest.CreateDetailDto> request) {
        Member member = memberRepository.findById(/*Long.valueOf(auth.getName())*/ memberId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));
        return ApiResponseDTO.onSuccess(wishCosmeticsService.createWishCosmetics(member, productImages, captureImages, request));
    }
}
