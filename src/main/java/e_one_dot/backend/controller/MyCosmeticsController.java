package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
import e_one_dot.backend.service.MagicLinkService;
import e_one_dot.backend.service.MemberService;
import e_one_dot.backend.service.MyCosmeticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MyCosmeticsController {
    private final MyCosmeticsService myCosmeticsService;
    private final MemberService memberService;

    /*@PostMapping("/wish-cosmetics")
    public ApiResponseDTO register(@RequestBody MyCosmeticsRequestDTO dto, @AuthenticationPrincipal String email) {
*/
    @PostMapping("/my-cosmetics")
    public ApiResponseDTO register(@RequestBody MyCosmeticsRequestDTO dto, @AuthenticationPrincipal String email) {
        // 로그를 찍어서 principal에 실제 어떤 값이 들어오는지 확인합니다.
        /*System.out.println("현재 로그인된 Principal: " + principal);*/
        System.out.println("컨트롤러로 넘어온 이메일 값: [" + email + "]");

        /*if (principal instanceof String) {
            System.out.println("Principal은 String 타입이며 값은: " + principal);
        }*/
        // 토큰에서 추출한 이메일로 실제 DB의 Member 엔티티 조회
        Member member = memberService.findByEmail(email);

        Long savedId = myCosmeticsService.register(dto, member);

        return ApiResponseDTO.onSuccess(savedId);
    }

    @GetMapping("/my-cosmetics")
    public ApiResponseDTO getMyCosmetics(@AuthenticationPrincipal String email) {
        Member member = memberService.findByEmail(email);

        // 서비스에서 해당 멤버의 화장품 DTO 리스트를 가져옴
        var responseList = myCosmeticsService.getMyCosmetics(member);

        return ApiResponseDTO.onSuccess(responseList);
    }

    // 내 화장품 디테일 요청 api
    @GetMapping("/my-cosmetics/{cosmeticId}")
    public ApiResponseDTO getCosmeticDetail(@PathVariable("cosmeticId") Long  id, @AuthenticationPrincipal String email) {

        Member member = memberService.findByEmail(email);

        var response = myCosmeticsService.getCosmeticDetail(id, member);

        return ApiResponseDTO.onSuccess(response) ;

    }
}
