package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.pouch.PouchRequest;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.service.PouchService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    /**
     * 파우치 수정
     */
    @Operation(
            summary = "파우치 수정",
            description = "파우치의 이름, 화장품, 와펜, 이미지 등을 수정합니다."
    )
    @PatchMapping("/{pouchId}")
    public ApiResponseDTO<PouchResponse.UpdateDto> updatePouch(
            @AuthUser Member member,
            @PathVariable("pouchId") Long pouchId,
            @RequestPart(required = false) MultipartFile pouchImage,  //이미지도 저장해야되는지 모르겟음.. 피드나 공유할 때 필요하려나 -> 파우치 목록 조회에서는 이미지로 보내주는게 간단할 것 같음
            @RequestPart PouchRequest.UpdateDto request) {
        return ApiResponseDTO.onSuccess(pouchService.updatePouch(member, pouchId, pouchImage, request));
    }
}
