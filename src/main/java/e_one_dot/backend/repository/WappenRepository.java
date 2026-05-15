package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Wappen;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface WappenRepository extends JpaRepository<Wappen, Long> {

    @Query("""
        select w
        from Wappen w
""")
    Slice<Wappen> findWappenList(Pageable pageable);
}
