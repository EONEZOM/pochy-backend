package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.WishCosmetics;
import e_one_dot.backend.repository.querydsl.WishCosmeticsCustomRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WishCosmeticsRepository extends JpaRepository<WishCosmetics, Long>, WishCosmeticsCustomRepository {

    Slice<WishCosmetics> findByMember(Member member, Pageable pageable);
}
