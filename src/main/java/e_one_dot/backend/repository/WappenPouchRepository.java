package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Wappen;
import e_one_dot.backend.domain.entity.WappenPouch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WappenPouchRepository extends JpaRepository<WappenPouch, Long> {
    // PouchId를 조건으로 WappenPouch 엔티티들을 조회합니다.
    List<WappenPouch> findAllByPouchId(Long pouchId);
}
