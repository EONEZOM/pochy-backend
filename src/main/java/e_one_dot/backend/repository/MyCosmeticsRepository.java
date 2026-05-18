package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.dto.feed.FindFeedCosmeticsDto;
import e_one_dot.backend.repository.querydsl.MyCosmeticsCustomRepository;
import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MyCosmeticsRepository extends JpaRepository<MyCosmetics,Long>, MyCosmeticsCustomRepository {
    List<MyCosmetics> findByMemberOrderByCreatedDateDesc(Member member);

    // 삭제 전 본인 확인 및 이미지 경로 조회를 위한 메서드
    List<MyCosmetics> findAllByMemberAndIdIn(Member member, List<Long> ids);

    // 위시 리스트에서 사용한 것과 같은 벌크 삭제 메서드 (S3 삭제가 필요 없을 때 사용)
    int deleteByMemberAndIdIn(Member member, List<Long> ids);

    List<MyCosmetics> findTop6ByMemberOrderByCreatedDateDesc(Member member);
    // Optional : 데이터가 존재하지 않을 경우 null 대신 비어 있는 Optional 객체를 반환
    Optional<MyCosmetics> findByIdAndMember(Long id, Member member);

    @Query("""
        select new e_one_dot.backend.dto.feed.FindFeedCosmeticsDto(mc.id, mc.imgUrl, mc.name, mc.brand, mc.memo, mc.category, mc.subCategory)
        from MyCosmetics mc
        join MyCosmeticsPouch mcp on mcp.myCosmetics.id = mc.id
        where mcp.pouch.id = :pouchId
""")
    List<FindFeedCosmeticsDto> findFeedCosmeticsList(@Param("pouchId") Long pouchId);

    // visibility 조건을 where절에 포함
    @Query("""
    select new e_one_dot.backend.dto.feed.FindFeedCosmeticsDto(
        mc.id, mc.imgUrl, mc.name, mc.brand, mc.memo, mc.category, mc.subCategory)
    from MyCosmetics mc
    join MyCosmeticsPouch mcp on mcp.myCosmetics.id = mc.id
    join Pouch p on p.id = mcp.pouch.id
    where p.id = :pouchId
      and p.visibility = true
""")
    List<FindFeedCosmeticsDto> findFeedCosmeticsListV2(@Param("pouchId") Long pouchId);
}

