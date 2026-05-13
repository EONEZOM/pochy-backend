package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.CustomUserDetails;
import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.service.PouchCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pouches")
@RequiredArgsConstructor
public class PouchController {
    private final PouchCommandService pouchCommandService;

    @PostMapping("/cosmetics")
    public ApiResponseDTO<String> addCosmeticToPouch(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody PouchRequestDTO.AddCosmeticToPouchDto request){
        // 서비스 호출하여 데이터 저장
        pouchCommandService.addCosmeticToPouch(userDetails.getMember(), request);

        return ApiResponseDTO.onSuccess("파우치에 화장품을 성공적으로 담았습니다.");
    }
}
