package e_one_dot.backend.controller;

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
    public ResponseEntity<String> updateNickname(@RequestBody @Valid MemberDto.NicknameRequest request) {
        return ResponseEntity.ok().body("닉네임은 " + request.getNickname());
    }

    @GetMapping("/nickname-auto")
    public ResponseEntity<String> autoNickname() {

        String nickName = nicknameService.generateRandomNickname();

        return ResponseEntity.ok().body("닉네임은 " + nickName);
    }
}
