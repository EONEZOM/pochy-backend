package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MyCosmeticsRepository extends JpaRepository<MyCosmetics, Long> {

    List<MyCosmetics> findTop6ByMemberOrderByCreatedDateDesc(Member member);
}
