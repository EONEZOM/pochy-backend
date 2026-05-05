package e_one_dot.backend.repository.querydsl;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.feed.FeedResponse;
import e_one_dot.backend.dto.feed.FeedSort;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;

@Repository
public interface PouchCustomRepository {

    Slice<FeedResponse.FeedDto> search(
            Member member,
            String keyword,
            Long lastId,
            Double lastScore,
            FeedSort sort,
            Integer size
    );
}
