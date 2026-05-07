package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.MemberDto;
import e_one_dot.backend.dto.profile.ProfileRequest;
import e_one_dot.backend.dto.profile.ProfileResponse;
import e_one_dot.backend.service.MemberService;
import e_one_dot.backend.service.NicknameService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final NicknameService nicknameService;
    private final MemberService memberService;

    /**
     * 닉네임 수정
     */
    @PatchMapping("/nickname")
    public ApiResponseDTO<String> updateNickname(@AuthUser Member member, @Valid @RequestBody MemberDto.NicknameRequest request) {
        memberService.updateNickname(member.getEmail(), request.getNickname());
        return ApiResponseDTO.onSuccess("닉네임이 성공적으로 변경되었습니다.");
    }

    /**
     * 닉네임 랜덤 생성
     */
    @GetMapping("/nickname-auto")
    public ApiResponseDTO<String> autoNickname() {
        String nickName = nicknameService.generateRandomNickname();
        return ApiResponseDTO.onSuccess(nickName);
    }

    /**
     * 마이 프로필 조회
     */
    @GetMapping
    public ApiResponseDTO<ProfileResponse.ProfileDto> getMyProfile(@AuthUser Member member) {
        return ApiResponseDTO.onSuccess(memberService.getMyProfile(member));
    }

    /**
     * 마이 프로필 수정
     */
    @PatchMapping
    public ApiResponseDTO<String> updateMyProfile(@AuthUser Member member,
                                                  @RequestPart(required = false) MultipartFile profileImage,
                                                  @RequestPart @Valid ProfileRequest.UpdateProfileDto request) {
        memberService.updateMyProfile(member, profileImage, request);
        return ApiResponseDTO.onSuccess("프로필 수정 성공");
    }
}
