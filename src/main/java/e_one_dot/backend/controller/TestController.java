package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("test")
    public ApiResponseDTO<?> test() {
        throw new BusinessBaseException(ErrorCode.MEMBER_ALREADY_EXISTS);
        //return ApiResponseDTO.onSuccess("");
    }

    //ALB 헬스체크용
    @GetMapping("/health")
    public ApiResponseDTO<String> health() {
        return ApiResponseDTO.onSuccess("헬스체크 성공");
    }
}
