package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.FavoritePouch;
import e_one_dot.backend.domain.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FavoritePouchRepository extends JpaRepository<FavoritePouch, Long> {

    boolean existsByMemberAndPouchId(Member member, Long pouchId);
}
