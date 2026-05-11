package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.EmoticonPouch;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.feed.EmoticonTypeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmoticonPouchRepository extends JpaRepository<EmoticonPouch, Long> {

    //EmoticonTypeProjection 쓰려면 alias 필요
    @Query("""
    SELECT distinct e.pouch.id as pouchId, e.type as type
    FROM EmoticonPouch e
    WHERE e.pouch.id IN :pouchIds
    GROUP BY e.pouch.id, e.type
""")
    List<EmoticonTypeProjection> findDistinctTypesByPouchIds(@Param("pouchIds") List<Long> pouchIds);

    @Query("""
        select distinct e.type
        from EmoticonPouch e
        where e.pouch.id = :pouchId
""")
    List<String> findEmotionTypesByPouchId(@Param("pouchId") Long pouchId);

    boolean existsByMemberAndPouchAndType(Member member, Pouch pouch, String type);
}
