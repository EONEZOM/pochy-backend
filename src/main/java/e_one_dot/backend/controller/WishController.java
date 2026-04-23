package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WishController {
    @GetMapping("/wishlist")
    public ApiResponseDTO wishlist(@RequestParam String cosName) {


        return ApiResponseDTO.onSuccess("위시 화장품은 ");
    }
}
