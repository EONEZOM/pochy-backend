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
    private static final String POUCH_DIRECTORY = "original/pouch";
    private final PouchRepository pouchRepository;
    private final ImageUrlUtil imageUrlUtil;
    private final S3UtilService s3UtilService;
    private final PouchTxService pouchTxService;

    /**
     * 파우치 생성
     */
    public Long createPouch(Member member, MultipartFile pouchImage, PouchRequest.CombinedAddDto request) {
        //S3 업로드
        String pouchImageKey = null;
        if (pouchImage != null) {
            pouchImageKey = s3UtilService.upload(pouchImage, POUCH_DIRECTORY);
        }

        try {
            return pouchTxService.savePouch(member, request.getPouchName(), pouchImageKey);
        } catch (Exception e) {
            if (pouchImageKey != null) {
                s3UtilService.delete(pouchImageKey); // 롤백 시 S3 파일 삭제
            }
            throw e;
        }
    }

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
    public PouchResponse.PouchUpdateDto updatePouch(Member member, Long pouchId, MultipartFile pouchImage, PouchRequest.PouchUpdateDto request) {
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
        return PouchResponse.PouchUpdateDto.builder()
                .pouchId(pouchId)
                .build();
    }

    /**
     * 파우치 완성 이미지 저장
     */
    @Transactional
    public String savePouchImage(Member member, Long pouchId, MultipartFile pouchImage) {
        // 1. 이미지 대상 파우치 조회
        Pouch pouch = pouchRepository.findByIdAndMember(pouchId, member)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.POUCH_NOT_FOUND));

        // 2. 기존 이미지가 있다면 삭제 (덮어쓰기 방지)
        if (pouch.getImageUrl() != null && !pouch.getImageUrl().isEmpty()) {
            s3UtilService.delete(pouch.getImageUrl());
        }

        // 3. S3에 이미지 업로드
        String key = s3UtilService.upload(pouchImage, POUCH_DIRECTORY);

        // 4. 파우치 테이블에 URL(또는 Key) 업데이트
        pouch.updateImageUrl(key);

        return imageUrlUtil.getCdnUrl(key); // 프론트에서 즉시 확인할 수 있게 CDN 주소 반환
    }
}
