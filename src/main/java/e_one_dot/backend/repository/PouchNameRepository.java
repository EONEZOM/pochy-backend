package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.PouchName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PouchNameRepository extends JpaRepository<PouchName, Long> {
}
