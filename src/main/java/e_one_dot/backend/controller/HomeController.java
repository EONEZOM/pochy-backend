package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.home.HomeResponseDto;
import e_one_dot.backend.service.HomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Home", description = "홈 화면 API")
@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {
    private final HomeService homeService;

    /**
     * 홈 화면 데이터 조회(닉네임, 위시 화장품 목록, 마이 화장품 목록, 조합 목록)
     */
    @Operation(
            summary = "홈 화면 조회",
            description = "사용자의 프로필 이미지, 닉네임, 위시 리스트, 마이 리스트, 피드를 조회합니다."
    )
    @GetMapping
    public ApiResponseDTO<HomeResponseDto.GetHomeData> getHomeData(@AuthUser Member member) {
        return ApiResponseDTO.onSuccess(homeService.getHomeData(member));
    }
}
