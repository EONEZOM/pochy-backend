package e_one_dot.backend.repository;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.domain.entity.WappenPouch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WappenPouchRepository extends JpaRepository<WappenPouch, Long> {
    // PouchId를 조건으로 WappenPouch 엔티티들을 조회합니다.
    List<WappenPouch> findAllByPouchId(Long pouchId);

    void deleteAllByPouch(Pouch pouch);
}
