package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// DTO를 엔티티로 변환
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyCosmeticsService {
    private final MyCosmeticsRepository myCosmeticsRepository;

    @Transactional
    public Long register (MyCosmeticsRequestDTO dto, Member member) {
        // DTO 데이터를 엔티티로 변환
        MyCosmetics myCosmetics = MyCosmetics.builder()
                .name(dto.getName())
                .brand(dto.getBrand())
                .category(dto.getCategory())
                .price(dto.getPrice())
                .feature(dto.getFeature())
                .memo(dto.getMemo())
                .imgUrl(dto.getImgUrl())
                .captureUrl(dto.getCaptureUrl())
                .member(member)
                .build();
        return myCosmeticsRepository.save(myCosmetics).getId();
    }
}
