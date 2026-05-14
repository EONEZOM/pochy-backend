package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.domain.entity.MyCosmeticsPouch;
import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.dto.pouch.FindPouchDto;
import e_one_dot.backend.dto.pouch.PouchRequest;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.repository.MyCosmeticsPouchRepository;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import e_one_dot.backend.repository.PouchRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import e_one_dot.backend.service.s3.S3UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PouchService {
    private static final String POUCH_DIRECTORY = "pouch";
    private final PouchRepository pouchRepository;
    private final ImageUrlUtil imageUrlUtil;
    private final S3UtilService s3UtilService;
    private final MyCosmeticsPouchRepository myCosmeticsPouchRepository;
    private final MyCosmeticsRepository myCosmeticsRepository;

    /**
     * 파우치 목록 조회
     */
    public PouchResponse.PouchListDto getPouchList(Member member, Pageable pageable) {
        Page<FindPouchDto> pouchList = pouchRepository.findAllByMember(member, pageable);
        List<PouchResponse.PouchDto> dtoList = pouchList.stream().map(pouch ->
                PouchResponse.PouchDto.builder()
                    .pouchId(pouch.getId())
                    .name(pouch.getName())
                    .imageUrl(imageUrlUtil.getCdnUrl(pouch.getImageUrl()))
                    .build()
        ).toList();

        return PouchResponse.PouchListDto.builder()
                .totalCount(pouchList.getTotalElements())
                .pouchList(dtoList)
                .build();
    }

    /**
     * 파우치 수정
     */
    @Transactional //트랜잭션 분리 필요..
    public PouchResponse.UpdateDto updatePouch(Member member, Long pouchId, MultipartFile pouchImage, PouchRequest.UpdateDto request) {
        Pouch pouch = pouchRepository.findByIdAndMember(pouchId, member)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        //파우치 이미지 있다면 업로드
        String url = pouch.getImageUrl();
        if (pouchImage != null) {
            url = s3UtilService.upload(pouchImage, POUCH_DIRECTORY);
        }

        //와펜 조합 수정 - 엔티티부터..


        //화장품 조합 수정
        myCosmeticsPouchRepository.deleteAllByPouch(pouch);
        List<MyCosmeticsPouch> myCosmeticsPouches = request.getCosmeticList().stream()
                .map(dto -> {
                    MyCosmetics myCosmetics = myCosmeticsRepository.findById(dto.getCosmeticId()).orElseThrow(() -> new BusinessBaseException(ErrorCode.MY_COSMETIC_NOT_FOUND));
                    return MyCosmeticsPouch.builder()
                                    .pouch(pouch)
                                    .myCosmetics(myCosmetics)
                                    .content(dto.getMemo())
                                    .xPoint(dto.getXPoint())
                                    .yPoint(dto.getYPoint())
                                    .zIndex(dto.getZIndex())
                                    .build();
                    }
                ).toList();
        myCosmeticsPouchRepository.saveAll(myCosmeticsPouches);

        //파우치 정보 수정
        pouch.update(request, url);
        return PouchResponse.UpdateDto.builder()
                .pouchId(pouch.getId())
                .build();
    }
}
