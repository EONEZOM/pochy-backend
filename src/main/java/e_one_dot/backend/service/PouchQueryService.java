package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmeticsPouch;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.domain.entity.WappenPouch;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.dto.wishCosmetics.PouchResponseDTO;
import e_one_dot.backend.repository.MyCosmeticsPouchRepository;
import e_one_dot.backend.repository.PouchRepository;
import e_one_dot.backend.repository.WappenPouchRepository;
import e_one_dot.backend.repository.WappenRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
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
    private final WappenPouchRepository wappenPouchRepository;
    private final ImageUrlUtil imageUrlUtil;

    public PouchResponse.PouchDetailDto getPouchDetail(Long pouchId, Member member) {
        // 1. 파우치 존재 확인 및 소유권 검증
        Pouch pouch = pouchRepository.findById(pouchId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        // 소유권 검증 (Controller에서 이미 검증하지 않았다면 반드시 수행)
        validatePouchOwner(pouch, member);

        List<WappenPouch> wappenPouches = wappenPouchRepository.findAllByPouchId(pouchId);

        // 2. 화장품 아이템 조회 및 DTO 변환 (이 부분이 누락되었거나 주석 처리되어 있었습니다)
        List<MyCosmeticsPouch> items = myCosmeticsPouchRepository.findAllByPouchId(pouchId);

        List<PouchResponse.PouchItemDetailDto> cosmeticDtos = items.stream()
                .map(item -> PouchResponse.PouchItemDetailDto.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .brand(item.getBrand())
                        .category(item.getCategory())
                        .subCategory(item.getSubCategory())
                        // 만약 feature가 MyCosmeticsPouch에 없다면 연관된 원본 엔티티에서 가져옵니다.
                        .feature(item.getMyCosmetics() != null ? item.getMyCosmetics().getFeature() : null)
                        .memo(item.getContent())
                        .xPoint(item.getXPoint())
                        .yPoint(item.getYPoint())
                        .zIndex(item.getZIndex())
                        .size(item.getSize())
                        .rotationAngle(item.getRotationAngle())
                        .myCosmeticId(item.getMyCosmetics() != null ? item.getMyCosmetics().getMember().getMember_id() : null)
                        .build())
                .collect(Collectors.toList());


        // 3. 변환 로직 (이제 getXPoint 등을 사용할 수 있습니다)
        List<PouchResponse.PouchWappenDetailDto> wappenDtos = wappenPouches.stream()
                .map(wp -> PouchResponse.PouchWappenDetailDto.builder()
                        .id(wp.getId()) // WappenPouch의 고유 ID
                        .wappenId(wp.getWappen().getId()) // 연결된 Wappen의 ID
                        .xPoint(wp.getXPoint()) // WappenPouch에 저장된 좌표값
                        .yPoint(wp.getYPoint())
                        .zIndex(wp.getZIndex())
                        .size(wp.getSize())
                        .rotationAngle(wp.getRotationAngle())
                        .build())
                .collect(Collectors.toList());

        /*// 3. DTO로 변환
        List<PouchResponseDTO.PouchItemDetailDto> itemDtos = items.stream()
                .map(item -> PouchResponseDTO.PouchItemDetailDto.builder()
                        .id(item.getId())
                        .content(item.getContent())
                        .xPoint(item.getXPoint())
                        .yPoint(item.getYPoint())
                        .zIndex(item.getZIndex())
                        .myCosmeticId(item.getMyCosmetics() != null ? item.getMyCosmetics().getId() : null)
                        .build())
                .collect(Collectors.toList());*/

        return PouchResponse.PouchDetailDto.builder()
                .pouchId(pouch.getId())
                .name(pouch.getName())
                .cosmetics(cosmeticDtos)
                .wappens(wappenDtos)
                .build();
    }

    /**
     *  파우치 공유
     */
    public PouchResponse.PouchDetailDto getSharePouchDetail(Long pouchId) {
        // 1. 파우치 존재 확인 및 소유권 검증
        Pouch pouch = pouchRepository.findById(pouchId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        List<WappenPouch> wappenPouches = wappenPouchRepository.findAllByPouchId(pouchId);

        // 2. 화장품 아이템 조회 및 DTO 변환 (이 부분이 누락되었거나 주석 처리되어 있었습니다)
        List<MyCosmeticsPouch> items = myCosmeticsPouchRepository.findAllByPouchId(pouchId);

        List<PouchResponse.PouchItemDetailDto> cosmeticDtos = items.stream()
                .map(item -> PouchResponse.PouchItemDetailDto.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .brand(item.getBrand())
                        .category(item.getCategory())
                        .subCategory(item.getSubCategory())
                        // 만약 feature가 MyCosmeticsPouch에 없다면 연관된 원본 엔티티에서 가져옵니다.
                        .feature(item.getMyCosmetics() != null ? item.getMyCosmetics().getFeature() : null)
                        .memo(item.getContent())
                        .xPoint(item.getXPoint())
                        .yPoint(item.getYPoint())
                        .zIndex(item.getZIndex())
                        .size(item.getSize())
                        .rotationAngle(item.getRotationAngle())
                        .myCosmeticId(item.getMyCosmetics() != null ? item.getMyCosmetics().getMember().getMember_id() : null)
                        .build())
                .collect(Collectors.toList());


        // 3. 변환 로직 (이제 getXPoint 등을 사용할 수 있습니다)
        List<PouchResponse.PouchWappenDetailDto> wappenDtos = wappenPouches.stream()
                .map(wp -> PouchResponse.PouchWappenDetailDto.builder()
                        .id(wp.getId()) // WappenPouch의 고유 ID
                        .wappenId(wp.getWappen().getId()) // 연결된 Wappen의 ID
                        .xPoint(wp.getXPoint()) // WappenPouch에 저장된 좌표값
                        .yPoint(wp.getYPoint())
                        .zIndex(wp.getZIndex())
                        .size(wp.getSize())
                        .rotationAngle(wp.getRotationAngle())
                        .build())
                .collect(Collectors.toList());

        /*// 3. DTO로 변환
        List<PouchResponseDTO.PouchItemDetailDto> itemDtos = items.stream()
                .map(item -> PouchResponseDTO.PouchItemDetailDto.builder()
                        .id(item.getId())
                        .content(item.getContent())
                        .xPoint(item.getXPoint())
                        .yPoint(item.getYPoint())
                        .zIndex(item.getZIndex())
                        .myCosmeticId(item.getMyCosmetics() != null ? item.getMyCosmetics().getId() : null)
                        .build())
                .collect(Collectors.toList());*/

        return PouchResponse.PouchDetailDto.builder()
                .pouchId(pouch.getId())
                .name(pouch.getName())
                .pouchImageUrl(imageUrlUtil.getCdnUrl(pouch.getImageUrl()))
                .cosmetics(cosmeticDtos)
                .wappens(wappenDtos)
                .build();
    }

    private void validatePouchOwner(Pouch pouch, Member member) {
        if (!pouch.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.POUCH_OWNER_INVALID);
        }
    }
}
