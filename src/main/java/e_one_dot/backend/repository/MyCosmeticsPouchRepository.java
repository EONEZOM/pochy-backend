package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.MyCosmeticsPouch;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.feed.FeedResponse;
import e_one_dot.backend.dto.feed.FindMyCosmeticsDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MyCosmeticsPouchRepository extends JpaRepository<MyCosmeticsPouch, Long> {

    @Query("""
        select new e_one_dot.backend.dto.feed.FindMyCosmeticsDto(mc.imgUrl, mp.content, mp.xPoint, mp.yPoint, mp.zIndex)
        from MyCosmeticsPouch mp
        join mp.myCosmetics mc
        where mp.pouch.id = :pouchId
""")
    List<FindMyCosmeticsDto> findByPouchId(@Param("Id") Long pouchId);

    // 특정 파우치 ID로 모든 아이템 조회
    List<MyCosmeticsPouch> findAllByPouchId(Long pouchId);

    // 특정 파우치 내 특정 화장품이 담겨 있는지 확인
    boolean existsByPouchIdAndMyCosmeticsId(Long pouchId, Long myCosmeticsId);
}
