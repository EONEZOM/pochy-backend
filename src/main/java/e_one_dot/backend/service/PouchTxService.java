package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.*;
import e_one_dot.backend.dto.pouch.PouchRequest;
import e_one_dot.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PouchTxService {
    private final PouchRepository pouchRepository;
    private final WappenPouchRepository wappenPouchRepository;
    private final WappenRepository wappenRepository;
    private final MyCosmeticsPouchRepository myCosmeticsPouchRepository;
    private final MyCosmeticsRepository myCosmeticsRepository;

    /**
     * 파우치 생성 트랜잭션
     */
    @Transactional
    public Long savePouch(Member member, String pouchName, String pouchImageKey) {
        Pouch pouch = Pouch.builder()
                .feedPouch(null)  //피드 개발할 때 다시 추가해야함
                .name(pouchName)
                .member(member)
                .imageUrl(pouchImageKey)
                .visibility(true)  //이거 동의 받는거 왜 없어졌지
                .build();
        return pouchRepository.save(pouch).getId();
    }

    /**
     * 파우치 수정 트랜잭션
     */
    @Transactional
    public String updatePouch(Member member, Long pouchId, PouchRequest.PouchUpdateDto request, String newImageUrl) {
        Pouch pouch = pouchRepository.findByIdAndMember(pouchId, member)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));
        // 새 이미지가 있을 때만 교체, 없으면 기존 유지
        String oldUrl = null;
        String finalUrl = pouch.getImageUrl();
        if (newImageUrl != null) {
            oldUrl = pouch.getImageUrl();  // 삭제 대상
            finalUrl = newImageUrl;
        }

        // 와펜 조합 수정 (N+1 개선)
        // Id 리스트로 한 번에 조회 후 Map 저장
        List<Long> wappenIds = request.getWappenList().stream()
                .map(PouchRequest.WappenDto::getWappenId).toList();
        Map<Long, Wappen> wappenMap = wappenRepository.findAllById(wappenIds).stream()
                .collect(Collectors.toMap(Wappen::getId, w -> w));

        wappenPouchRepository.deleteAllByPouch(pouch);
        List<WappenPouch> wappenPouches = request.getWappenList().stream()
                .map(dto -> {
                    Wappen wappen = Optional.ofNullable(wappenMap.get(dto.getWappenId()))
                            .orElseThrow(() -> new BusinessBaseException(ErrorCode.WAPPEN_NOT_FOUND));
                    return WappenPouch.builder()
                            .wappen(wappen).pouch(pouch)
                            .xPoint(dto.getXpoint()).yPoint(dto.getYpoint()).zIndex(dto.getZindex())
                            .size(dto.getSize()).rotationAngle(dto.getRotationAngle())
                            .build();
                }).toList();
        wappenPouchRepository.saveAll(wappenPouches);

        // 화장품 조합 수정 (N+1 개선)
        List<Long> cosmeticIds = request.getCosmeticList().stream()
                .map(PouchRequest.CosmeticsDto::getCosmeticId).toList();
        Map<Long, MyCosmetics> cosmeticsMap = myCosmeticsRepository.findAllById(cosmeticIds).stream()
                .collect(Collectors.toMap(MyCosmetics::getId, c -> c));

        myCosmeticsPouchRepository.deleteAllByPouch(pouch);
        List<MyCosmeticsPouch> myCosmeticsPouches = request.getCosmeticList().stream()
                .map(dto -> {
                    MyCosmetics myCosmetics = Optional.ofNullable(cosmeticsMap.get(dto.getCosmeticId()))
                            .orElseThrow(() -> new BusinessBaseException(ErrorCode.MY_COSMETIC_NOT_FOUND));
                    return MyCosmeticsPouch.builder()
                            .pouch(pouch).myCosmetics(myCosmetics).content(dto.getMemo())
                            .xPoint(dto.getXpoint()).yPoint(dto.getYpoint()).zIndex(dto.getZindex())
                            .size(dto.getSize()).rotationAngle(dto.getRotationAngle())
                            .build();
                }).toList();
        myCosmeticsPouchRepository.saveAll(myCosmeticsPouches);

        //파우치 정보 수정
        pouch.update(request, finalUrl);
        return oldUrl;  // null이면 호출부에서 삭제 안 함
    }
}
