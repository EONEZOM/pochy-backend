package e_one_dot.backend.repository.querydsl;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;

@Repository
public interface WishCosmeticsCustomRepository {

    Slice<WishCosmetics> search(
            Member member,
            String keyword,
            String category,
            String subCategory,
            Integer minPrice,
            Integer maxPrice,
            Long lastId,
            Integer size,
            String sort
    );
}
