package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Combination;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CombinationRepository extends JpaRepository<Combination, Long> {

    List<Combination> findTop6ByMemberOrderByCreatedDateDesc(Member member);
}
