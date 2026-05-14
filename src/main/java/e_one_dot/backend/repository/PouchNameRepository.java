package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.PouchName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PouchNameRepository extends JpaRepository<PouchName, Long> {
    // Native Query를 사용하여 DB 레벨에서 랜덤으로 3개를 가져옵니다.
    @Query(value = "SELECT * FROM pouch_name ORDER BY RAND() LIMIT 3", nativeQuery = true)
    List<PouchName> findRandomNames();
}
