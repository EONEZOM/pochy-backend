package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.ProfileDefaultImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfileDefaultImageRepository extends JpaRepository<ProfileDefaultImage, Long> {

    @Query("""
        select p.imageUrl
        from ProfileDefaultImage p
""")
    List<String> findAllImageUrls();
}
