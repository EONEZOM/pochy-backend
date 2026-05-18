package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.domain.entity.Wappen;
import e_one_dot.backend.domain.entity.WappenPouch;
import e_one_dot.backend.dto.WappenRequestDTO;
import e_one_dot.backend.repository.PouchRepository;
import e_one_dot.backend.repository.WappenPouchRepository;
import e_one_dot.backend.repository.WappenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Transactional
@RequiredArgsConstructor
public class WappenCommandService {
    private final WappenPouchRepository wappenPouchRepository;
    private final WappenRepository wappenRepository;
    private final PouchRepository pouchRepository;

    public List<WappenPouch> addWappensToPouch(Member member, WappenRequestDTO.AddWappenListDto request, Long pouchId) {
        // 1. 파우치 존재 및 소유권 검증
        Pouch pouch = pouchRepository.findById(pouchId)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        if (!pouch.getMember().getMember_id().equals(member.getMember_id())) {
            throw new BusinessBaseException(ErrorCode.POUCH_OWNER_INVALID);
        }

        // 2. 와펜 아이템 변환 및 저장
        List<WappenPouch> wappenItems = request.getItems().stream()
                .map(itemDto -> {
                    Wappen wappen = wappenRepository.findById(itemDto.getWappenId())
                            .orElseThrow(() -> new BusinessBaseException(ErrorCode.WAPPEN_NOT_FOUND));

                    return WappenPouch.builder()
                            .pouch(pouch)
                            .wappen(wappen)
                            .xPoint(itemDto.getXPoint())
                            .yPoint(itemDto.getYPoint())
                            .zIndex(itemDto.getZIndex() != null ? itemDto.getZIndex() : 0)
                            .size(itemDto.getSize())
                            .rotationAngle(itemDto.getRotationAngle())
                            .build();
                })
                .collect(Collectors.toList());

        return wappenPouchRepository.saveAll(wappenItems);
    }
}
