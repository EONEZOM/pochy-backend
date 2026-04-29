package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.WishCosmetics;
import e_one_dot.backend.repository.WishCosmeticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishCosmeticsTxService {
    private final WishCosmeticsRepository wishCosmeticsRepository;

    @Transactional
    public List<WishCosmetics> saveWishCosmeticsList(List<WishCosmetics> wishCosmetics) {
        return wishCosmeticsRepository.saveAll(wishCosmetics);
    }

    @Transactional
    public WishCosmetics saveWishCosmetics(WishCosmetics wishCosmetics) {
        return wishCosmeticsRepository.save(wishCosmetics);
    }
}
