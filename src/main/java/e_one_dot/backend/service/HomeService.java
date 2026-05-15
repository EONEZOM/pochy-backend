package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.home.HomeResponseDto;
import e_one_dot.backend.repository.PouchRepository;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import e_one_dot.backend.repository.WishCosmeticsRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeService {
    private final WishCosmeticsRepository wishCosmeticsRepository;
    private final MyCosmeticsRepository myCosmeticsRepository;
    private final PouchRepository pouchRepository;
    private final ImageUrlUtil imageUrlUtil;

    /**
     * 홈 화면 데이터 조회
     */
    public HomeResponseDto.GetHomeData getHomeData(Member member) {

        List<HomeResponseDto.Detail> wishList = getWishList(member);  //위시 리스트
        List<HomeResponseDto.Detail> myList = getMyList(member);      //마이 리스트
        List<HomeResponseDto.Detail> feedList = getFeedList(member);  //피드 조합 리스트
        return HomeResponseDto.GetHomeData.builder()
                .profileUrl(imageUrlUtil.getCdnUrl(member.getProfileImgUrl()))
                .nickname(member.getNickname())
                .wishList(wishList)
                .myList(myList)
                .feed(feedList)
                .build();
    }

    //피드 조회
    private List<HomeResponseDto.Detail> getFeedList(Member member) {
        return pouchRepository.findTop6ByMemberOrderByCreatedDateDesc(member).stream()
                .map(feed -> HomeResponseDto.Detail.builder()
                        .id(feed.getId())
                        .imageUrl(imageUrlUtil.getCdnUrl(feed.getImageUrl()))
                        .build()
                ).toList();
    }

    //마이 리스트 조회
    private List<HomeResponseDto.Detail> getMyList(Member member) {
        return myCosmeticsRepository.findTop6ByMemberOrderByCreatedDateDesc(member).stream()
                .map(myCosmetics -> HomeResponseDto.Detail.builder()
                        .id(myCosmetics.getId())
                        .imageUrl(imageUrlUtil.getCdnUrl(myCosmetics.getImgUrl()))
                        .build()
                ).toList();
    }

    //위시 리스트 조회
    private List<HomeResponseDto.Detail> getWishList(Member member) {
        return wishCosmeticsRepository.findTop6ByMemberOrderByCreatedDateDesc(member).stream()
                .map(wishCosmetics -> HomeResponseDto.Detail.builder()
                        .id(wishCosmetics.getId())
                        .imageUrl(imageUrlUtil.getCdnUrl(wishCosmetics.getImgUrl()))
                        .build()
                ).toList();
    }
}
