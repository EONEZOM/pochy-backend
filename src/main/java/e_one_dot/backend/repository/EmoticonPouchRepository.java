package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.EmoticonPouch;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmoticonPouchRepository extends JpaRepository<EmoticonPouch, Long> {

    @Query("""
    SELECT e.pouch.id, e.type 
    FROM EmoticonPouch e 
    WHERE e.pouch.id IN :pouchIds
    GROUP BY e.pouch.id, e.type
""")
    List<Object[]> findDistinctTypesByPouchIds(@Param("pouchIds") List<Long> pouchIds);
}
