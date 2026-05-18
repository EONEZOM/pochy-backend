package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.*;
import e_one_dot.backend.dto.PouchRequestDTO;
import e_one_dot.backend.repository.MyCosmeticsPouchRepository;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import e_one_dot.backend.repository.PouchRepository;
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
    private final MyCosmeticsRepository myCosmeticsRepository;
    private final PouchRepository pouchRepository;

    public List<MyCosmeticsPouch> addCosmeticsToPouch(Member member, PouchRequestDTO.AddCosmeticListDto request, Long pouchId) {

        // 1. 대상 파우치 조회 및 소유권 검증
        Pouch pouch = pouchRepository.findById(pouchId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        validatePouchOwner(pouch, member);

        // 2. 요청받은 아이템 리스트를 엔티티로 변환
        List<MyCosmeticsPouch> pouchItems = request.getItems().stream()
                .map(itemDto -> createPouchItem(itemDto, pouch, member))
                .collect(Collectors.toList());

        // 3. 한 번에 저장 (Batch Insert 효과)
        return myCosmeticsPouchRepository.saveAll(pouchItems);
    }

    private MyCosmeticsPouch createPouchItem(PouchRequestDTO.AddCosmeticDetailDto itemDto, Pouch pouch, Member member) {
        // 화장품 존재 여부 확인
        MyCosmetics myCosmetics = myCosmeticsRepository.findById(itemDto.getMyCosmeticId())
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MY_COSMETIC_NOT_FOUND));

        // 화장품 소유권 검증
        if (!myCosmetics.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.MY_COSMETIC_OWNER_INVALID);
        }

        System.out.println(itemDto.getZIndex() + " " + itemDto.getYPoint() + " " + itemDto.getXPoint() + " 시바아아아아");
        // 구조에 맞춘 빌더 생성
        return MyCosmeticsPouch.builder()
                .pouch(pouch)
                .myCosmetics(myCosmetics)
                // --- 원본 정보 복사 ---
                .name(myCosmetics.getName())
                .brand(myCosmetics.getBrand())
                .category(myCosmetics.getCategory())
                .subCategory(myCosmetics.getSubCategory())
                .content(itemDto.getMemo())
                .xPoint(itemDto.getXPoint())
                .yPoint(itemDto.getYPoint())
                .zIndex(itemDto.getZIndex() != null ? itemDto.getZIndex() : 0)
                .size(itemDto.getSize())
                .rotationAngle(itemDto.getRotationAngle())
                .build();
    }

    private void validatePouchOwner(Pouch pouch, Member member) {
        if (!pouch.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.POUCH_OWNER_INVALID);
        }
    }
}
