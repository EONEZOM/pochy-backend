package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
import e_one_dot.backend.dto.MyCosmeticsResponseDTO;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    public List<MyCosmeticsResponseDTO> getMyCosmetics(Member member) {
        // Repository에서 특정 멤버의 데이터를 최신순으로 가져옴
        List<MyCosmetics> entities = myCosmeticsRepository.findByMemberOrderByCreatedDateDesc(member);

        // 엔티티 리스트를 DTO 리스트로 변환하여 반환
        return entities.stream()
                .map(entity -> MyCosmeticsResponseDTO.builder()
                        .id(entity.getId())
                        .name(entity.getName())
                        .brand(entity.getBrand())
                        .category(entity.getCategory())
                        .price(entity.getPrice())
                        .feature(entity.getFeature())
                        .memo(entity.getMemo())
                        .imgUrl(entity.getImgUrl())
                        .captureUrl(entity.getCaptureUrl())
                        .createdAt(entity.getCreatedDate()) // 엔티티의 생성일
                        .build())
                .toList();
    }

    public MyCosmeticsResponseDTO getCosmeticDetail(Long id, Member member) {
        // ID와 멤버 정보 모두를 만족하는 엔티티를 찾고 없으면 예외 처리함.
        MyCosmetics entity =
                myCosmeticsRepository.findByIdAndMember(id, member)
                        .orElseThrow(() -> new BusinessBaseException(ErrorCode.NOT_FOUND));
        // 엔티티를 DTO로 변환하여 반환함
        return MyCosmeticsResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .brand(entity.getBrand())
                .category(entity.getCategory())
                .price(entity.getPrice())
                .feature(entity.getFeature())
                .memo(entity.getMemo())
                .imgUrl(entity.getImgUrl())
                .captureUrl(entity.getCaptureUrl())
                .createdAt(entity.getCreatedDate())
                .build();
    }
}
