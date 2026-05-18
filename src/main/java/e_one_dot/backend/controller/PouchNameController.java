package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.PouchNameDTO;
import e_one_dot.backend.service.PouchNameService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "PouchName", description = "파우치 이름 API")
@RestController
@RequestMapping("/api/pouch-names")
@RequiredArgsConstructor
public class PouchNameController {

    private final PouchNameService pouchNameService;
    /**
     * 랜덤 파우치 이름 3개를 반환하는 API
     */
    @GetMapping("/random")
    public ResponseEntity<PouchNameDTO.PouchNameListDto> getRandomNames() {
        PouchNameDTO.PouchNameListDto response = pouchNameService.getRandomPouchNames();
        return ResponseEntity.ok(response);
    }
}
