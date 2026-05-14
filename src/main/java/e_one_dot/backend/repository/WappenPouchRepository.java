package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.domain.entity.WappenPouch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WappenPouchRepository extends JpaRepository<WappenPouch, Long> {

    void deleteAllByPouch(Pouch pouch);
}
