package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.CustomUserDetails;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.dto.WappenRequestDTO;
import e_one_dot.backend.dto.wishCosmetics.PouchResponseDTO;
import e_one_dot.backend.service.PouchCommandService;
import e_one_dot.backend.service.PouchQueryService;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.pouch.PouchRequest;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.service.PouchService;
import e_one_dot.backend.service.WappenCommandService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/api/pouches")
@RequiredArgsConstructor
public class PouchController {
    private final PouchCommandService pouchCommandService;
    private final PouchQueryService pouchQueryService;
    private final WappenCommandService wappenCommandService;

    private final PouchService pouchService;

    // 파우치 생성
    @PostMapping
    public ApiResponseDTO<String> createPouch(
            @AuthUser Member member,
            @RequestPart MultipartFile pouchImage,
            @RequestPart PouchRequest.CombinedAddDto request){
        // 서비스 호출하여 데이터 저장
        // 다음 3개 메서드 하나의 트랜잭션으로 합쳐야함 나중에 리팩토링하기..
        Long pouchId = pouchService.createPouch(member, pouchImage, request);
        pouchCommandService.addCosmeticsToPouch(member, request.getCosmeticList(), pouchId);
        wappenCommandService.addWappensToPouch(member, request.getWappenList(), pouchId);
        return ApiResponseDTO.onSuccess("파우치 생성 성공");
    }

    //파우치 상세 조회
    @GetMapping("/{pouchId}")
    public ApiResponseDTO<PouchResponse.PouchDetailDto> getPouchDetail(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long pouchId) {

        PouchResponse.PouchDetailDto response = pouchQueryService.getPouchDetail(pouchId, userDetails.getMember());
        return ApiResponseDTO.onSuccess(response);
    }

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
    public ApiResponseDTO<PouchResponse.PouchUpdateDto> updatePouch(
            @AuthUser Member member,
            @PathVariable("pouchId") Long pouchId,
            @RequestPart(required = false) MultipartFile pouchImage,  //이미지도 저장해야되는지 모르겟음.. 피드나 공유할 때 필요하려나 -> 파우치 목록 조회에서는 이미지로 보내주는게 간단할 것 같음
            @RequestPart PouchRequest.PouchUpdateDto request) {
        return ApiResponseDTO.onSuccess(pouchService.updatePouch(member, pouchId, pouchImage, request));
    }

    // 파우치 사진 저장
    @PatchMapping(value = "/{pouchId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDTO<String> uploadPouchCompositeImage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long pouchId,
            @RequestPart("pouchImage") MultipartFile pouchImage) {

        String uploadedUrl = pouchService.savePouchImage(userDetails.getMember(), pouchId, pouchImage);
        return ApiResponseDTO.onSuccess(uploadedUrl);
    }
}
