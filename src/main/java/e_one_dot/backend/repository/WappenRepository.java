package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Wappen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WappenRepository extends JpaRepository<Wappen, Long> {
}
