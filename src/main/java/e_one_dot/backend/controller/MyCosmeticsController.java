package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
import e_one_dot.backend.service.MagicLinkService;
import e_one_dot.backend.service.MyCosmeticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MyCosmeticsController {
    private final MyCosmeticsService myCosmeticsService;
    private final MagicLinkService magicLinkService;

    @PostMapping("/wish-cosmetics")
    public ApiResponseDTO register(@RequestBody MyCosmeticsRequestDTO dto, @AuthenticationPrincipal String email) {

        // 토큰에서 추출한 이메일로 실제 DB의 Member 엔티티 조회


        return ApiResponseDTO.onSuccess(dto);
    }

}
