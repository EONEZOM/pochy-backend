package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MyCosmeticsRepository extends JpaRepository<MyCosmetics,Long> {
    List<MyCosmetics> findByMemberOrderByCreatedDateDesc(Member member);

    Optional<MyCosmetics> findByIdAndMember(Long id, Member member);
}
