package e_one_dot.backend.dto.feed;

import lombok.*;
import org.springframework.data.domain.Slice;

import java.time.LocalDateTime;
import java.util.List;

public class FeedResponse {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FeedListDto {
        private List<FeedDto> feedDtoList;
        Long lastId;
        Double lastScore;
        boolean hasNext;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FeedDto {
        private Long pouchId;
        private Double pouchScore;   //커서
        private String userName;
        private String profileImageUrl;
        private String pouchName;
        private String pouchImageUrl;
        private LocalDateTime createdAt;  //파우치 생성 시간
        private boolean isFavorite;  //즐겨찾기 여부
        private List<String> emoticonTypeList;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FavoriteListDto {
        private List<FavoriteDto> favoriteDtoList;
        Long lastId;
        boolean hasNext;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FavoriteDto {
        private Long pouchId;
        private String userName;
        private String pouchName;
        private String pouchImageUrl;
        private List<String> emoticonTypeList;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FeedDetailDto {
        private String profileImageUrl;
        private String userName;
        private String pouchName;
        private boolean isFavorite;
        private List<String> emoticonTypeList;
        private List<FindMyCosmeticsDto> myCosmeticsList;
    }

    /*@Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MyCosmeticsDto {
        private String productImageUrl;
        private String content;
        private Double xPoint;
        private Double yPoint;
        private Integer zIndex;
    }*/
}
