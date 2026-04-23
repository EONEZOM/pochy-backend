package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.WishCosmetics;
import e_one_dot.backend.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {
    private final WishlistRepository wishlistRepository;

    public String viewWishlist() {
        List<WishCosmetics> wishList = wishlistRepository.findAll();
        return wishList.toString();
    }
}
