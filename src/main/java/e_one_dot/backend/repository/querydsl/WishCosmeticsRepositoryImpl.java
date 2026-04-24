package e_one_dot.backend.repository.querydsl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.QWishCosmetics;
import e_one_dot.backend.domain.entity.WishCosmetics;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class WishCosmeticsRepositoryImpl implements WishCosmeticsCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Slice<WishCosmetics> search(Member member, String keyword, Integer minPrice, Integer maxPrice, Long lastId, Pageable pageable) {
        QWishCosmetics wc = QWishCosmetics.wishCosmetics;

        BooleanBuilder builder = new BooleanBuilder();

        builder.and(wc.member.eq(member));

        // 검색어
        if (keyword != null && !keyword.isEmpty()) {
            builder.and(wc.name.containsIgnoreCase(keyword));
        }

        // 가격
        if (minPrice != null) {
            builder.and(wc.price.goe(minPrice));
        }

        if (maxPrice != null) {
            builder.and(wc.price.loe(maxPrice));
        }

        // 커서
        if (lastId != null) {
            if (isDesc(pageable)) {
                builder.and(wc.id.lt(lastId));
            } else {
                builder.and(wc.id.gt(lastId));
            }
        }

        List<WishCosmetics> content = queryFactory
                .selectFrom(wc)
                .where(builder)
                .orderBy(getOrder(pageable))
                .limit(pageable.getPageSize() + 1)
                .fetch();

        return toSlice(content, pageable);
    }

    //Slice 생성
    private Slice<WishCosmetics> toSlice(List<WishCosmetics> content, Pageable pageable) {

        boolean hasNext = false;

        if (content.size() > pageable.getPageSize()) {
            hasNext = true;
            content.remove(pageable.getPageSize());
        }

        return new SliceImpl<>(content, pageable, hasNext);
    }

    private OrderSpecifier<?>[] getOrder(Pageable pageable) {
        QWishCosmetics wc = QWishCosmetics.wishCosmetics;

        return pageable.getSort().stream()
                .map(order -> order.isAscending() ? wc.id.asc() : wc.id.desc())
                .toArray(OrderSpecifier[]::new);
    }

    private boolean isDesc(Pageable pageable) {
        return pageable.getSort().getOrderFor("id").isDescending();
    }
}
