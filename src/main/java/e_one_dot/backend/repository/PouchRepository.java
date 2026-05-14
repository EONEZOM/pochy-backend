package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.feed.FindPouchDto;
import e_one_dot.backend.repository.querydsl.PouchCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import e_one_dot.backend.dto.feed.FindFavoriteDto;

import java.util.List;
import java.util.Optional;

@Repository
public interface PouchRepository extends JpaRepository<Pouch, Long>, PouchCustomRepository {

    List<Pouch> findTop6ByMemberOrderByCreatedDateDesc(Member member);

    @Query(
            "select new e_one_dot.backend.dto.feed.FindFavoriteDto(p.id, m.nickname, p.name, p.imageUrl) " +
                    "from Pouch p " +
                    "join p.member m " +  //명시적 조인 -> N+1 문제 방지
                    "join FavoritePouch f " +
                    "on f.pouch = p " +
                    "where f.member = :member " +
                    "and (:lastId is null or p.id < :lastId) " +
                    "order by p.id desc "
    )
    List<FindFavoriteDto> findFavoritePouch(@Param("member") Member member, @Param("lastId") Long lastId, Pageable pageable);

    @Query("""
        select new e_one_dot.backend.dto.feed.FindPouchDto(p.id, p.imageUrl, m.nickname, p.name, p.visibility)
        from Pouch p
        join p.member m
        where p.id = :pouchId
""")
    Optional<FindPouchDto> findPouchDetail(@Param("pouchId") Long pouchId);

    Page<e_one_dot.backend.dto.pouch.FindPouchDto> findAllByMember(Member member, Pageable pageable);

    Optional<Pouch> findByIdAndMember(Long pouchId, Member member);
}
