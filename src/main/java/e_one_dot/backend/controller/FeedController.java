package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.feed.FeedRequest;
import e_one_dot.backend.dto.feed.FeedResponse;
import e_one_dot.backend.dto.feed.FeedSort;
import e_one_dot.backend.service.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {
    private final FeedService feedService;

    /**
     * 피드 목록 조회(추천순, 최신순 정렬, 검색)
     */
    @GetMapping
    public ApiResponseDTO<FeedResponse.FeedListDto> getFeedList(
            @AuthUser Member member,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false) Double lastScore,
            @RequestParam(required = false) FeedSort sort,
            @RequestParam(required = false) Integer size) {
        return ApiResponseDTO.onSuccess(feedService.getFeedList(member, keyword, lastId, lastScore, sort, size));
    }

    /**
     * 피드 즐겨찾기 목록 조회
     */
    @GetMapping("/favorites")
    public ApiResponseDTO<FeedResponse.FavoriteListDto> getFavoriteList(
            @AuthUser Member member,
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        return ApiResponseDTO.onSuccess(feedService.getFavoriteList(member, lastId, size));
    }

    /**
     * 피드 상세 조회
     */
    @GetMapping("/{pouchId}")
    public ApiResponseDTO<FeedResponse.FeedDetailDto> getFeedDetail(@AuthUser Member member, @PathVariable Long pouchId) {
        return ApiResponseDTO.onSuccess(feedService.getFeedDetail(member, pouchId));
    }
}
