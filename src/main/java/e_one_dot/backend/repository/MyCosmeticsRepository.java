package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.repository.querydsl.MyCosmeticsCustomRepository;
import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MyCosmeticsRepository extends JpaRepository<MyCosmetics,Long>, MyCosmeticsCustomRepository {
    List<MyCosmetics> findByMemberOrderByCreatedDateDesc(Member member);

    List<MyCosmetics> findTop6ByMemberOrderByCreatedDateDesc(Member member);
    // Optional : 데이터가 존재하지 않을 경우 null 대신 비어 있는 Optional 객체를 반환
    Optional<MyCosmetics> findByIdAndMember(Long id, Member member);
}
