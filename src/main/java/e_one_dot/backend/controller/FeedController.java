package e_one_dot.backend.controller;

import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.common.auth.AuthUser;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.feed.FeedRequest;
import e_one_dot.backend.dto.feed.FeedResponse;
import e_one_dot.backend.dto.feed.FeedSort;
import e_one_dot.backend.dto.feed.FindFeedCosmeticsDto;
import e_one_dot.backend.service.FeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Feed", description = "피드 API")
@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {
    private final FeedService feedService;

    /**
     * 피드 목록 조회(추천순, 최신순 정렬, 검색)
     */
    @Operation(
            summary = "피드 목록 조회(추천순, 최신순 정렬, 검색)",
            description = "첫 요청에서는 lastId, lastScore가 null이고, 다음 요청에서는 첫 요청의 응답으로 받은 lastId, lastScore를 입력\n" +
                    "sort는 enum값으로 RECOMMEND(추천순)와 LATEST(최신순) 중 입력")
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
    @Operation(
            summary = "피드 즐겨찾기 목록 조회",
            description = "첫 요청에서는 lastId가 null이고, 다음 요청에서는 첫 요청의 응답으로 받은 lastId를 입력. size는 지정하지 않을 경우 10개씩 조회됨")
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
    @Operation(
            summary = "피드 상세 조회",
            description = "피드의 상세 데이터를 조회합니다.")
    @GetMapping("/pouches/{pouchId}")
    public ApiResponseDTO<FeedResponse.FeedDetailDto> getFeedDetail(@AuthUser Member member, @PathVariable Long pouchId) {
        return ApiResponseDTO.onSuccess(feedService.getFeedDetail(member, pouchId));
    }

    /**
     * 피드 상세에서 화장품 목록 조회
     */
    @Operation(
            summary = "피드 상세 - 화장품 목록 조회",
            description = "피드의 파우치에 포함된 화장품 목록을 조회합니다.")
    @GetMapping("/pouches/{pouchId}/cosmetics")
    public ApiResponseDTO<List<FindFeedCosmeticsDto>> getFeedCosmetics(@PathVariable Long pouchId) {
        return ApiResponseDTO.onSuccess(feedService.getFeedCosmetics(pouchId));
    }

    /**
     * 피드 즐겨찾기 추가
     */
    @Operation(
            summary = "피드 즐겨찾기 추가",
            description = "피드의 파우치에 즐겨찾기를 적용합니다.")
    @PostMapping("/favorites/pouches/{pouchId}")
    public ApiResponseDTO<String> addFavorite(@AuthUser Member member, @PathVariable @Positive Long pouchId) {
        feedService.addFavorite(member, pouchId);
        return ApiResponseDTO.onSuccess("즐겨찾기 성공");
    }

    /**
     * 피드 즐겨찾기 해제
     */
    @Operation(
            summary = "피드 즐겨찾기 해제",
            description = "피드의 파우치에 즐겨찾기를 해제합니다.")
    @DeleteMapping("/favorites/pouches/{pouchId}")
    public ApiResponseDTO<String> removeFavorite(@AuthUser Member member, @PathVariable @Positive Long pouchId) {
        feedService.removeFavorite(member, pouchId);
        return ApiResponseDTO.onSuccess("즐겨찾기 해제 성공");
    }

    /**
     * 피드 이모티콘 반응 누르기
     */
    @Operation(
            summary = "피드 이모티콘 반응 누르기",
            description = "피드의 파우치에 이모티콘 반응을 추가합니다.")
    @PostMapping("/emoticons/pouches/{pouchId}")
    public ApiResponseDTO<String> addEmoticon(@AuthUser Member member, @PathVariable @Positive Long pouchId, @RequestParam String type) {
        feedService.addEmoticon(member, pouchId, type);
        return ApiResponseDTO.onSuccess("이모티콘 추가 성공");
    }

}
