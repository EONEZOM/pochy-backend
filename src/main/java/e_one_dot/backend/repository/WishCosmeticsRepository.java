package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WishCosmeticsRepository extends JpaRepository<WishCosmetics, Long> {
}
