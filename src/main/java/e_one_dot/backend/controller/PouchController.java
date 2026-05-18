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
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.http.ResponseEntity.ok;

@Tag(name = "Pouch", description = "파우치 API")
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
    @Operation(
            summary = "파우치 생성",
            description = "파우치와 파우치에 넣을 내 화장품과 와펜을 조합해 생성합니다."
    )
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
    @Operation(
            summary = "파우치 상세 조회",
            description = "파우치를 상세 조회합니다."
    )
    @GetMapping("/{pouchId}")
    public ApiResponseDTO<PouchResponse.PouchDetailDto> getPouchDetail(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long pouchId) {

        PouchResponse.PouchDetailDto response = pouchQueryService.getPouchDetail(pouchId, userDetails.getMember());
        return ApiResponseDTO.onSuccess(response);
    }

    /**
     * 파우치 공유 화면인데 상세 조회랑 똑같음(근데 비회원도 접근 가능)
     */
    @Operation(
            summary = "공유한 파우치 조회",
            description = "공유한 파우치를 조회합니다. 파우치 상세 조회 데이터와 동일하나 로그인 없이 조회 가능합니다."
    )
    @GetMapping("/{pouchId}/share")
    public ApiResponseDTO<PouchResponse.PouchDetailDto> getSharePouchDetail(
            @PathVariable Long pouchId) {
        PouchResponse.PouchDetailDto response = pouchQueryService.getSharePouchDetail(pouchId);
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
