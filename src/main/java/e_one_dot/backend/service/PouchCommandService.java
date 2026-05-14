package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.*;
import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.repository.MyCosmeticsPouchRepository;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import e_one_dot.backend.repository.PouchRepository;
import e_one_dot.backend.repository.WappenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class PouchCommandService {

    private final MyCosmeticsPouchRepository myCosmeticsPouchRepository;
    private final MyCosmeticsRepository myCosmeticsRepository; // 내 화장품 조회용
    private final PouchRepository pouchRepository; // 파우치 조회용
    private final WappenRepository wappenRepository;


    public List<MyCosmeticsPouch> addItemToPouch(Member member, PouchRequestDTO.AddItemListDto request) {

        // 파우치 존재 여부 및 소유권 확인
        Pouch pouch = pouchRepository.findById(request.getPouchId())
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        // 본인의 것인지 검증하는 로직 (GUEST 권한 등 보안 체크)
        if (!pouch.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.POUCH_OWNER_INVALID);
        }

        List<MyCosmeticsPouch> pouchItems = request.getItems().stream()
                .map(itemDto -> {

                    // 필수 값 검증 (화장품 ID나 와펜 ID 중 하나는 반드시 있어야 함)
                    if (itemDto.getMyCosmeticId() == null && itemDto.getWappenId() == null) {
                        throw new BusinessBaseException(ErrorCode.NOT_FOUND);
                    }

                // 공통 필드 세팅을 위한 빌더 생성
                MyCosmeticsPouch.MyCosmeticsPouchBuilder builder = MyCosmeticsPouch.builder()
                        .pouch(pouch)
                        .content(itemDto.getContent())
                        .xPoint(itemDto.getXPoint())
                        .yPoint(itemDto.getYPoint())
                        .zIndex(itemDto.getZIndex() != null ? itemDto.getZIndex() : 0);
                    // 화장품 vs 와펜 판별 및 데이터 로딩
                    if (itemDto.getMyCosmeticId() != null) {
                        MyCosmetics myCosmetics = myCosmeticsRepository.findById(itemDto.getMyCosmeticId())
                                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MY_COSMETIC_NOT_FOUND));

                        if (!myCosmetics.getMember().getMember_id().equals(member.getMember_id())) {
                            throw new BusinessBaseException(ErrorCode.MY_COSMETIC_OWNER_INVALID);
                        }
                        builder.myCosmetics(myCosmetics);

                    } else if (itemDto.getWappenId() != null) {
                        Wappen wappen = wappenRepository.findById(itemDto.getWappenId())
                                .orElseThrow(() -> new BusinessBaseException(ErrorCode.WAPPEN_NOT_FOUND));
                        builder.wappen(wappen);
                    }

                    return builder.build();
                })
                .collect(Collectors.toList());
        return myCosmeticsPouchRepository.saveAll(pouchItems);
    }
}
