package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.NicknameAdj;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AdjectiveRepository extends JpaRepository<NicknameAdj, Long> {
    @Query (value = "SELECT * FROM Nickname_adj ORDER BY RAND() LIMIT 1", nativeQuery = true)
    NicknameAdj findRandomAdj();
}
