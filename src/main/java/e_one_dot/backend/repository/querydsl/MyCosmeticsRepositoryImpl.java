package e_one_dot.backend.repository.querydsl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import e_one_dot.backend.domain.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MyCosmeticsRepositoryImpl implements MyCosmeticsCustomRepository {

    private final JPAQueryFactory queryFactory;
    private static final int PAGE_SIZE = 10;   // 기본 페이지 사이즈

    @Override
    public Slice<MyCosmetics> search(
            Member member,
            String keyword,
            String category,
            String subCategory,
            /*Integer minPrice,
            Integer maxPrice,*/
            Long lastId,
            Integer size,
            String sort
    ) {

         QMyCosmetics wc = QMyCosmetics.myCosmetics;

         BooleanBuilder builder = new BooleanBuilder();

        // 회원 조건
        builder.and(wc.member.eq(member));

        // keyword 전처리 - "원" 제거 후 숫자만 추출
        String priceKeyword = keyword.replaceAll("[^0-9]", ""); // 숫자 외 문자 전부 제거


        // keyword 검색 (OR 조건)
        if (keyword != null && !keyword.isEmpty()) {
            BooleanExpression keywordCondition = wc.name.containsIgnoreCase(keyword)
                    .or(wc.brand.containsIgnoreCase(keyword))
                    .or(wc.category.containsIgnoreCase(keyword))
                    .or(wc.subCategory.containsIgnoreCase(keyword))
                    .or(wc.feature.containsIgnoreCase(keyword))
                    .or(wc.memo.containsIgnoreCase(keyword));


            builder.and(keywordCondition);
        }

        // 카테고리
        if (category != null && !category.isEmpty()) {
            builder.and(wc.category.eq(category));
        }

        if (subCategory != null && !subCategory.isEmpty()) {
            builder.and(wc.subCategory.eq(subCategory));
        }

        //정렬
        boolean isDesc = !"asc".equalsIgnoreCase(sort);
        if (lastId != null) {
            if (isDesc) {
                builder.and(wc.id.lt(lastId));
            } else {
                builder.and(wc.id.gt(lastId));
            }
        }

        if (size == null || size <= 0) {
            size = PAGE_SIZE;
        }

        List<MyCosmetics> content = queryFactory
                .selectFrom(wc)
                .where(builder)
                .orderBy(isDesc ? wc.id.desc() : wc.id.asc())
                .limit(size + 1)  //1개 더 많이 조회
                .fetch();

        return toSlice(content, size);
    }

    // Slice 변환
    private Slice<MyCosmetics> toSlice(List<MyCosmetics> content, int size) {

        boolean hasNext = content.size() > size;
        if (hasNext) {
            content.remove(size); // 마지막 요소 제거
        }
        return new SliceImpl<>(content, Pageable.ofSize(size), hasNext);
    }
}
