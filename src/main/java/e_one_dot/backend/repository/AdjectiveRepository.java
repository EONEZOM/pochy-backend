package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Nickname_adj;
import e_one_dot.backend.domain.entity.Nickname_noun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AdjectiveRepository extends JpaRepository<Nickname_adj, Long> {
    @Query (value = "SELECT * FROM Nickname_adj ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Nickname_adj findRandomAdj();
}
