package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.CustomUserDetails;
import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.dto.wishCosmetics.PouchResponseDTO;
import e_one_dot.backend.service.PouchCommandService;
import e_one_dot.backend.service.PouchQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pouches")
@RequiredArgsConstructor
public class PouchController {
    private final PouchCommandService pouchCommandService;
    private final PouchQueryService pouchQueryService;

    @PostMapping("/items")
    public ApiResponseDTO<String> addItemToPouch(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody PouchRequestDTO.AddItemListDto request){
        // 서비스 호출하여 데이터 저장
        pouchCommandService.addItemToPouch(userDetails.getMember(), request);

        return ApiResponseDTO.onSuccess("파우치에 아이템을 성공적으로 담았습니다.");
    }

    @GetMapping("/{pouchId}")
    public ApiResponseDTO<PouchResponseDTO.PouchDetailDto> getPouchDetail(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long pouchId) {

        PouchResponseDTO.PouchDetailDto response = pouchQueryService.getPouchDetail(pouchId, userDetails.getMember());
        return ApiResponseDTO.onSuccess(response);
    }
}
