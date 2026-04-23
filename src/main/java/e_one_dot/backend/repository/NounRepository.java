package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.NicknameNoun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NounRepository extends JpaRepository<NicknameNoun, Long> {
    @Query (value = "SELECT * FROM Nickname_noun ORDER BY RAND() LIMIT 1", nativeQuery = true)
    NicknameNoun findRandomNoun();
}
