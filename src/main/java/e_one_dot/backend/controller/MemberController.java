package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.MemberDto;
import e_one_dot.backend.service.NicknameService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final NicknameService nicknameService;

    @PatchMapping("/nickname")
    public ApiResponseDTO updateNickname(@RequestBody @Valid MemberDto.NicknameRequest request) {
        return ApiResponseDTO.onSuccess("닉네임은 " + request.getNickname());
    }

    @GetMapping("/nickname-auto")
    public ApiResponseDTO autoNickname() {

        String nickName = nicknameService.generateRandomNickname();

        return ApiResponseDTO.onSuccess("닉네임은 " + nickName);
    }
}
