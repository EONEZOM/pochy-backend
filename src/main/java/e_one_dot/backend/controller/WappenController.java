package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.dto.wappen.WappenResponse;
import e_one_dot.backend.service.WappenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Wappen", description = "와펜 API")
@RestController
@RequestMapping("/api/wappens")
@RequiredArgsConstructor
public class WappenController {
    private final WappenService wappenService;

    /**
     * 와펜 목록 조회
     */
    @Operation(
            summary = "와펜 목록 조회",
            description = "와펜 목록을 조회합니다.\n\n" +
                    "page는 0부터 지정(기본값 0), 응답으로 hasNext가 true라면 다음 페이지 목록 존재(page + 1)\n\n" +
                    "size 지정 안하면 기본값 20\n\n" +
                    "sort 지정 안하면 id 기준으로 오름차순"
    )
    @GetMapping
    public ApiResponseDTO<WappenResponse.WappenListDto> getWappenList(
            @PageableDefault(
                    size = 20,
                    sort = "id"
            ) Pageable pageable) {
        return ApiResponseDTO.onSuccess(wappenService.getWappenList(pageable));
    }
}
