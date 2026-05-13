package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.service.PouchService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pouches")
@RequiredArgsConstructor
public class PouchController {

    private final PouchService pouchService;

    /**
     * 파우치 목록 조회
     */
    @Operation(
            summary = "파우치 목록 조회",
            description = "파우치 목록을 조회합니다. page, size 지정 안하면 page=0, size=20이 기본값입니다."
    )
    @GetMapping
    public ApiResponseDTO<PouchResponse.PouchListDto> getPouchList(
            @AuthUser Member member,
            @PageableDefault(
                    sort = "createdDate",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {
        return ApiResponseDTO.onSuccess(pouchService.getPouchList(member, pageable));
    }
}
