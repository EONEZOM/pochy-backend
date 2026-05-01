package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.WishCosmetics;
import e_one_dot.backend.repository.querydsl.WishCosmeticsCustomRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishCosmeticsRepository extends JpaRepository<WishCosmetics, Long>, WishCosmeticsCustomRepository {

    Optional<WishCosmetics> findByIdAndMember(Long id, Member member);

    List<WishCosmetics> findTop6ByMemberOrderByCreatedDateDesc(Member member);

    int deleteByMemberAndIdIn(Member member, List<Long> ids);  //벌크연산, 영속화, cascade 적용 안됨 주의
}
