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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class WishCosmeticsRepositoryImpl implements WishCosmeticsCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Slice<WishCosmetics> search(
            Member member,
            String keyword,
            String category,
            String subCategory,
            Integer minPrice,
            Integer maxPrice,
            Long lastId,
            Pageable pageable
    ) {

        QWishCosmetics wc = QWishCosmetics.wishCosmetics;

        BooleanBuilder builder = new BooleanBuilder();

        // 회원 조건
        builder.and(wc.member.eq(member));

        // keyword 검색 (OR 조건)
        if (keyword != null && !keyword.isEmpty()) {
            builder.and(
                    wc.name.containsIgnoreCase(keyword)
                            .or(wc.brand.containsIgnoreCase(keyword))
                            .or(wc.category.containsIgnoreCase(keyword))
                            .or(wc.subCategory.containsIgnoreCase(keyword))
                            .or(wc.feature.containsIgnoreCase(keyword))
                            .or(wc.memo.containsIgnoreCase(keyword))
                            // price는 숫자라 문자열 변환 필요
                            .or(wc.price.stringValue().startsWith(keyword))  //like 'keyword%' 가격은 앞에서부터 스캔 가능
            );
        }

        // 카테고리
        if (category != null && !category.isEmpty()) {
            builder.and(wc.category.eq(category));
        }

        if (subCategory != null && !subCategory.isEmpty()) {
            builder.and(wc.subCategory.eq(subCategory));
        }

        // 가격 필터
        if (minPrice != null) {
            builder.and(wc.price.goe(minPrice));
        }

        if (maxPrice != null) {
            builder.and(wc.price.loe(maxPrice));
        }

        // 커서 기반 (정렬 방향에 따라 다름)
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

    // Slice 변환
    private Slice<WishCosmetics> toSlice(List<WishCosmetics> content, Pageable pageable) {

        boolean hasNext = false;

        if (content.size() > pageable.getPageSize()) {
            hasNext = true;
            content.remove(pageable.getPageSize());
        }

        return new SliceImpl<>(content, pageable, hasNext);
    }

    // 정렬 처리
    private OrderSpecifier<?>[] getOrder(Pageable pageable) {
        QWishCosmetics wc = QWishCosmetics.wishCosmetics;

        return pageable.getSort().stream()
                .map(order -> order.isAscending()
                        ? wc.id.asc()
                        : wc.id.desc()
                )
                .toArray(OrderSpecifier[]::new);
    }

    // 정렬 방향 체크
    private boolean isDesc(Pageable pageable) {
        Sort.Order order = pageable.getSort().getOrderFor("id");
        return order == null || order.isDescending(); // 기본값: 최신순(desc)
    }
}
