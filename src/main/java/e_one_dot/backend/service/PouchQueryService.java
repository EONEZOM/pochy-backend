package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmeticsPouch;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.wishCosmetics.PouchResponseDTO;
import e_one_dot.backend.repository.MyCosmeticsPouchRepository;
import e_one_dot.backend.repository.PouchRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class PouchQueryService {

    private final PouchRepository pouchRepository;
    private final MyCosmeticsPouchRepository myCosmeticsPouchRepository;

    public PouchResponseDTO.PouchDetailDto getPouchDetail(Long pouchId, Member member) {
        // 1. 파우치 존재 확인 및 소유권 검증
        Pouch pouch = pouchRepository.findById(pouchId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        // 2. 해당 파우치의 아이템들 조회
        List<MyCosmeticsPouch> items = myCosmeticsPouchRepository.findAllByPouchId(pouchId);

        // 3. DTO로 변환
        List<PouchResponseDTO.PouchItemDetailDto> itemDtos = items.stream()
                .map(item -> PouchResponseDTO.PouchItemDetailDto.builder()
                        .id(item.getId())
                        .content(item.getContent())
                        .xPoint(item.getXPoint())
                        .yPoint(item.getYPoint())
                        .zIndex(item.getZIndex())
                        .myCosmeticId(item.getMyCosmetics() != null ? item.getMyCosmetics().getId() : null)
                        .wappenId(item.getWappen() != null ? item.getWappen().getId() : null)
                        .build())
                .collect(Collectors.toList());

        return PouchResponseDTO.PouchDetailDto.builder()
                .pouchId(pouch.getId())
                .name(pouch.getName())
                .items(itemDtos)
                .build();
    }
}
