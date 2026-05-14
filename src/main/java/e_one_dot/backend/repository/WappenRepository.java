package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Wappen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WappenRepository extends JpaRepository<Wappen, Long> {
    Optional<Wappen> findByName(String name);
    boolean existsByName(String name);
}