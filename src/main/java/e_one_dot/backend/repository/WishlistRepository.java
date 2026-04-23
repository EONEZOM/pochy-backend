package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.WishCosmetics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<WishCosmetics, Long> {

}
