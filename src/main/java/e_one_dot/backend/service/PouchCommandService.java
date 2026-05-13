package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.domain.entity.MyCosmeticsPouch;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.repository.MyCosmeticsPouchRepository;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import e_one_dot.backend.repository.PouchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class PouchCommandService {

    private final MyCosmeticsPouchRepository myCosmeticsPouchRepository;
    private final MyCosmeticsRepository myCosmeticsRepository; // 내 화장품 조회용
    private final PouchRepository pouchRepository; // 파우치 조회용

    public MyCosmeticsPouch addCosmeticToPouch(Member member, PouchRequestDTO.AddCosmeticToPouchDto request) {
        // 내 화장품 존재 여부 및 소유권 확인
        MyCosmetics myCosmetics = myCosmeticsRepository.findById((request.getMyCosmeticId()))
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MY_COSMETIC_NOT_FOUND));

        // 파우치 존재 여부 및 소유권 확인
        Pouch pouch = pouchRepository.findById(request.getPouchId())
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        // 본인의 것인지 검증하는 로직 (GUEST 권한 등 보안 체크)
        if (!pouch.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.POUCH_OWNER_INVALID);
        }

        if (!myCosmetics.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.MY_COSMETIC_OWNER_INVALID);
        }

        // MyCosmeticsPouch 엔티티 생성
        MyCosmeticsPouch myCosmeticsPouch = MyCosmeticsPouch.builder()
                .content(request.getContent())
                .xPoint(request.getXPoint())
                .yPoint(request.getYPoint())
                .zIndex(request.getZIndex())
                .myCosmetics(myCosmetics)
                .pouch(pouch)
                .build();

        // 저장 및 반환
        return myCosmeticsPouchRepository.save(myCosmeticsPouch);
    }
}
