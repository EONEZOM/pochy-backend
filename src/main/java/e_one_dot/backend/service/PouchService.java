package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.*;
import e_one_dot.backend.dto.pouch.FindPouchDto;
import e_one_dot.backend.dto.pouch.PouchRequest;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.repository.*;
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
    private final PouchTxService pouchTxService;

    /**
     * 파우치 목록 조회
     */
    @Transactional(readOnly = true)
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
    public PouchResponse.UpdateDto updatePouch(Member member, Long pouchId, MultipartFile pouchImage, PouchRequest.UpdateDto request) {
        //파우치 이미지 있다면 업로드
        String updatedUrl = null;
        if (pouchImage != null) {
            updatedUrl = s3UtilService.upload(pouchImage, POUCH_DIRECTORY);
        }

        String oldUrl = null;
        try {
            oldUrl = pouchTxService.updatePouch(member, pouchId, request, updatedUrl);
        } catch (Exception e) {  //DB 저장 실패 시, 새로 업로드한 사진 롤백 삭제
            if (updatedUrl != null) {
                s3UtilService.delete(updatedUrl);
            }
            throw e;
        }

        //DB까지 성공했으므로 예전 사진 S3에서 삭제
        if (oldUrl != null && !oldUrl.isBlank()) {
            s3UtilService.delete(oldUrl);
        }
        return PouchResponse.UpdateDto.builder()
                .pouchId(pouchId)
                .build();
    }
}
