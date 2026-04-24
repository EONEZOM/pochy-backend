package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.MemberDto;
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

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final NicknameService nicknameService;
    private final MemberService memberService;

    @PatchMapping("/nickname")
    public ApiResponseDTO updateNickname(@Valid @RequestBody MemberDto.NicknameRequest request) {
        // SecurityContext에서 현재 로그인된 사용자의 이메일을 가져옵니다.
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        memberService.updateNickname(email, request.getNickname());

        return ApiResponseDTO.onSuccess("닉네임이 성공적으로 변경되었습니다.");
    }

    @GetMapping("/nickname-auto")
    public ApiResponseDTO autoNickname() {
        String nickName = nicknameService.generateRandomNickname();
        return ApiResponseDTO.onSuccess(nickName);
    }
}
