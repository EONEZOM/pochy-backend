package e_one_dot.backend.repository.querydsl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.feed.FeedResponse;
import e_one_dot.backend.dto.feed.FeedSort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

import static e_one_dot.backend.domain.entity.QFavoritePouch.favoritePouch;
import static e_one_dot.backend.domain.entity.QFeedPouch.feedPouch;
import static e_one_dot.backend.domain.entity.QPouch.pouch;
import static e_one_dot.backend.domain.entity.QMember.member;

@Repository
@RequiredArgsConstructor
public class PouchRepositoryImpl implements PouchCustomRepository {
    private final JPAQueryFactory queryFactory;
    private static final int PAGE_SIZE = 10;

    @Override
    public Slice<FeedResponse.FeedDto> search(Member member, String keyword, Long lastId, Double lastScore, FeedSort sort, Integer size) {
        int pageSize = (size != null) ? size : PAGE_SIZE;
        sort = (sort == null)? FeedSort.LATEST : sort;

        BooleanBuilder builder = new BooleanBuilder();

        // 키워드 조건
        if (StringUtils.hasText(keyword)) {
            builder.and(pouch.name.containsIgnoreCase(keyword))
                    .and(pouch.member.nickname.containsIgnoreCase(keyword));
        }

        // 커서 조건
        if (lastId != null) {
            builder.and(cursorCondition(lastId, lastScore, sort));
        }

        // 정렬
        OrderSpecifier<?>[] orderSpecifier = getOrderSpecifier(sort);

        //dto로 프로젝션
        List<FeedResponse.FeedDto> content = queryFactory
                .select(Projections.fields(FeedResponse.FeedDto.class,
                            pouch.id.as("pouchId"),
                            pouch.feedPouch.score.as("pouchScore"),
                            pouch.member.nickname.as("userName"),
                            pouch.member.profileImgUrl.as("profileImageUrl"),
                            pouch.name.as("pouchName"),
                            pouch.imageUrl.as("pouchImageUrl"),
                            pouch.createdDate.as("createdAt"),
                            favoritePouch.id.isNotNull().as("isFavorite")  //즐겨찾기 여부 boolean
                        ))
                .from(pouch)
                .where(builder)
                .join(pouch.feedPouch, feedPouch)
                .leftJoin(favoritePouch)  //left outer join해야 즐겨찾기에 없어도 조회됨
                .on(favoritePouch.pouch.eq(pouch).and(favoritePouch.member.eq(member)))
                .orderBy(orderSpecifier)
                .limit(pageSize + 1L)
                .fetch();

        boolean hasNext = content.size() > pageSize;
        if (hasNext) {
            content.remove(content.size() - 1);
        }

        return new SliceImpl<>(content, Pageable.unpaged(), hasNext);
    }

    private BooleanExpression cursorCondition(Long lastId, Double lastScore, FeedSort sort) {

        return switch (sort) {
            case LATEST -> {
                // lastId에 해당하는 pouch의 createdDate를 서브쿼리로 가져와서 그보다 작은 것들 조회
                LocalDateTime cursorDate = queryFactory
                        .select(pouch.createdDate)
                        .from(pouch)
                        .where(pouch.id.eq(lastId))
                        .fetchOne();

                if (cursorDate == null) yield null;

                yield pouch.createdDate.lt(cursorDate)
                        .or(pouch.createdDate.eq(cursorDate)
                                .and(pouch.id.lt(lastId)));
            }
            case RECOMMENDED -> {
                if (lastScore == null || lastId == null) yield null;

                yield pouch.feedPouch.score.lt(lastScore)
                        .or(pouch.feedPouch.score.eq(lastScore)
                                .and(pouch.id.lt(lastId)));
            }
        };
    }

    private OrderSpecifier<?>[] getOrderSpecifier(FeedSort sort) {
        return switch (sort) {
            case LATEST -> new OrderSpecifier[]{
                    pouch.createdDate.desc(),
                    pouch.id.desc()
            };
            case RECOMMENDED -> new OrderSpecifier[]{
                    pouch.feedPouch.score.desc(),
                    pouch.id.desc()
            };
        };
    }
}
