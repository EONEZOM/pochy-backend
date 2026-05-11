package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.EmoticonPouch;
import e_one_dot.backend.domain.entity.FavoritePouch;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.feed.*;
import e_one_dot.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedService {
    private final PouchRepository pouchRepository;
    private final EmoticonPouchRepository emoticonRepository;
    private final FavoritePouchRepository favoriteRepository;
    private final MyCosmeticsPouchRepository myCosmeticsPouchRepository;
    private final MyCosmeticsRepository myCosmeticsRepository;

    private static final int DEFAULT_SIZE = 10;

    @Value("${aws.s3.bucket-name}")
    private String bucket;

    /**
     * 피드 목록 조회
     */
    public FeedResponse.FeedListDto getFeedList(Member member, String keyword, Long lastId, Double lastScore, FeedSort sort, Integer size) {
        Slice<FeedResponse.FeedDto> slice = pouchRepository.search(member, keyword, lastId, lastScore, sort, size);
        List<FeedResponse.FeedDto> pouchList = slice.getContent();

        FeedResponse.FeedDto last = null;
        if (!pouchList.isEmpty()) {
            last = pouchList.get(Math.max(pouchList.size() - 1, 0));  //마지막 요소의 커서를 구하기 위해

            //이모티콘 조회 -> 파우치와 1대다 관계여서 별도로 조회
            //파우치 id 리스트 추출
            List<Long> pouchIds = pouchList.stream()
                    .map(FeedResponse.FeedDto::getPouchId)
                    .toList();

            Map<Long, List<String>> emoticonMap = getEmoticonList(pouchIds);
            //조회한 이모티콘 리스트 dto에 담기
            for (FeedResponse.FeedDto dto : pouchList) {
                List<String> types = emoticonMap.getOrDefault(dto.getPouchId(), List.of());
                dto.setEmoticonTypeList(types);
            }
        }
        Long nextLastId = slice.hasNext() ? pouchList.get(pouchList.size() - 1).getPouchId() : null;

        return FeedResponse.FeedListDto.builder()
                .feedDtoList(pouchList)
                .hasNext(slice.hasNext())
                .lastId(nextLastId)
                .lastScore(last == null? 0 : last.getPouchScore())
                .build();
    }

    /**
     * 피드 즐겨찾기 목록 조회
     */
    public FeedResponse.FavoriteListDto getFavoriteList(Member member, Long lastId, Integer size) {
        //즐겨찾기한 파우치 조회
        List<FindFavoriteDto> findFavoriteDtoList = pouchRepository.findFavoritePouch(member, lastId, PageRequest.ofSize(size + 1));

        //다음에 조회할 요소가 존재하는지
        boolean hasNext = findFavoriteDtoList.size() >= size + 1;
        int actualSize = hasNext ? findFavoriteDtoList.size() - 1 : findFavoriteDtoList.size();  //응답할 땐 맨 마지막 요소 없애야함
        List<FeedResponse.FavoriteDto> favoriteDtoList = findFavoriteDtoList.stream()
                .limit(actualSize)
                .map(find ->
                        FeedResponse.FavoriteDto.builder()
                                .pouchId(find.getPouchId())
                                .userName(find.getUserName())
                                .pouchName(find.getPouchName())
                                .pouchImageUrl(find.getPouchImageUrl())
                                .build())
                .toList();

        //각 파우치의 이모티콘 조회
        if (!favoriteDtoList.isEmpty()) {
            //파우치 id 리스트 추출
            List<Long> pouchIds = favoriteDtoList.stream()
                    .map(FeedResponse.FavoriteDto::getPouchId)
                    .toList();

            Map<Long, List<String>> emoticonMap = getEmoticonList(pouchIds);
            //조회한 이모티콘들 dto에 담기
            for (FeedResponse.FavoriteDto dto : favoriteDtoList) {
                List<String> types = emoticonMap.getOrDefault(dto.getPouchId(), List.of());
                dto.setEmoticonTypeList(types);
            }
        }

        //조회한 파우치의 마지막 id = 다음 요청에 쓰일 lastId
        Long nextLastId = hasNext ? favoriteDtoList.get(favoriteDtoList.size() - 1).getPouchId() : null;

        return FeedResponse.FavoriteListDto.builder()
                .favoriteDtoList(favoriteDtoList)
                .lastId(nextLastId)
                .hasNext(hasNext)
                .build();
    }

    /**
     * 피드 상세 조회
     */
    public FeedResponse.FeedDetailDto getFeedDetail(Member member, Long pouchId) {
        //파우치 조회
        FindPouchDto findPouch = pouchRepository.findPouchDetail(pouchId).orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));
        //파우치 공개여부 검사
        if (!findPouch.isVisibility()) {
            throw new BusinessBaseException(ErrorCode.POUCH_IS_PRIVATE);
        }

        //즐겨찾기 조회
        boolean isFavorite = favoriteRepository.existsByMemberAndPouchId(member, pouchId);

        //이모티콘 조회
        List<String> emoticonTypeList = emoticonRepository.findEmotionTypesByPouchId(pouchId);

        //내 화장품 조회
        List<FindMyCosmeticsDto> myCosmeticsList = myCosmeticsPouchRepository.findByPouchId(pouchId);

        return FeedResponse.FeedDetailDto.builder()
                .pouchId(findPouch.getPouchId())
                .profileImageUrl(findPouch.getProfileImageUrl())
                .userName(findPouch.getUserName())
                .pouchName(findPouch.getPouchName())
                .isFavorite(isFavorite)
                .emoticonTypeList(emoticonTypeList)
                .myCosmeticsList(myCosmeticsList)
                .build();
    }

    /**
     * 피드 화장품 목록 조회
     */
    public List<FindFeedCosmeticsDto> getFeedCosmetics(Long pouchId) {
        return myCosmeticsRepository.findFeedCosmeticsListV2(pouchId).stream()
                .peek(dto -> {
                    //url에 버킷 경로 추가
                    String url = dto.getProductImageUrl();
                    dto.setUrl(url.startsWith("my_product_img/")? getPublicUrl(url) : url);
                }).toList();
    }

    /**
     * 피드 파우치 즐겨찾기
     */
    @Transactional
    public void addFavorite(Member member, Long pouchId) {
        Pouch pouch = pouchRepository.findById(pouchId).orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        //중복 검사
        if (favoriteRepository.existsByMemberAndPouchId(member, pouchId)) {
            throw new BusinessBaseException(ErrorCode.FAVORITE_ALREADY_EXIST);
        }
        favoriteRepository.save(FavoritePouch.builder()
                .member(member)
                .pouch(pouch)
                .build());
    }

    /**
     * 피드 파우치 즐겨찾기 해제
     */
    @Transactional
    public void removeFavorite(Member member, Long pouchId) {
        //이미 해제된 상태
        if (!favoriteRepository.existsByMemberAndPouchId(member, pouchId)) {
            throw new BusinessBaseException(ErrorCode.FAVORITE_ALREADY_REMOVED);
        }
        favoriteRepository.deleteByMemberAndPouchId(member, pouchId);
    }

    /**
     * 피드 파우치에 이모티콘 반응 누르기
     */
    @Transactional
    public void addEmoticon(Member member, Long pouchId, String type) {
        Pouch pouch = pouchRepository.findById(pouchId).orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        //중복 검사 - 이미 같은 사용자가 같은 파우치에 같은 타입의 이모티콘을 눌렀으면 에러
        if (emoticonRepository.existsByMemberAndPouchAndType(member, pouch, type)) {
            throw new BusinessBaseException(ErrorCode.EMOTICON_ALREADY_EXIST);
        }
        emoticonRepository.save(EmoticonPouch.builder()
                        .type(type)
                        .member(member)
                        .pouch(pouch)
                        .build());
    }


    //이모티콘 조회해서 map에 저장
    private Map<Long, List<String>> getEmoticonList(List<Long> pouchIds) {
        List<EmoticonTypeProjection> result = emoticonRepository.findDistinctTypesByPouchIds(pouchIds);
        Map<Long, List<String>> emoticonMap = new HashMap<>();

        for (EmoticonTypeProjection row : result) {
            emoticonMap.computeIfAbsent(row.getPouchId(), k -> new ArrayList<>())
                    .add(row.getType());
        }
        return emoticonMap;
    }

    private String getPublicUrl(String key) {
        return key == null? null : "https://" + bucket + ".s3.amazonaws.com/" + key;
    }
}
