package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Nickname_noun;
import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NounRepository extends JpaRepository<Nickname_noun, Long> {
    @Query (value = "SELECT * FROM Nickname_noun ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Nickname_noun findRandomNoun();
}
