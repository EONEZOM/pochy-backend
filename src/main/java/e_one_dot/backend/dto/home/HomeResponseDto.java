package e_one_dot.backend.dto.home;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class HomeResponseDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GetHomeData {
        private String profileUrl;
        private String nickname;
        private List<Detail> wishList;
        private List<Detail> myList;
        private List<Detail> feed;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        private Long id;
        private String imageUrl;
    }
}
