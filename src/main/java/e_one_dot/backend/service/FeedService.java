package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.feed.FeedResponse;
import e_one_dot.backend.dto.feed.FeedSort;
import e_one_dot.backend.repository.EmoticonPouchRepository;
import e_one_dot.backend.repository.PouchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FeedService {
    private final PouchRepository pouchRepository;
    private final EmoticonPouchRepository emoticonRepository;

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

            List<Object[]> result = emoticonRepository.findDistinctTypesByPouchIds(pouchIds);
            Map<Long, List<String>> emoticonMap = new HashMap<>();

            for (Object[] row : result) {
                Long pouchId = (Long) row[0];
                String type = (String) row[1];

                emoticonMap
                        .computeIfAbsent(pouchId, k -> new ArrayList<>())
                        .add(type);
            }

            //조회한 이모티콘 리스트 dto에 담기
            for (FeedResponse.FeedDto dto : pouchList) {
                List<String> types = emoticonMap.getOrDefault(dto.getPouchId(), List.of());
                dto.setEmoticonTypeList(types);
            }
        }

        return FeedResponse.FeedListDto.builder()
                .feedDtoList(pouchList)
                .hasNext(slice.hasNext())
                .lastId(last == null? 0 : last.getPouchId())
                .lastScore(last == null? 0 : last.getPouchScore())
                .build();

        /*return FeedResponse.FeedListDto.builder()
                .feedDtoList(slice.map(combination -> {
                    Member member = combination.getMember();

                    return FeedResponse.FeedDto.builder()
                            .pouchId(combination.getId())
                            .userName(member.getNickname())  //N+1문제
                            .profileImageUrl(member.getProfileImgUrl())   //N+1문제
                            .pouchName(combination.getName())
                            .createdAt(combination.getCreatedDate())
                            .time(LocalDateTime.now())
                            .emoticonList(List.of(FeedResponse.EmoticonDto.builder()
                                            .type("웃음")
                                            .build(),
                                    FeedResponse.EmoticonDto.builder()
                                            .type("따봉")
                                            .build())
                            )
                            .build();
                }))
                .build();*/
    }
}
