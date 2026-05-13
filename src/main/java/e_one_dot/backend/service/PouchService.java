package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.pouch.FindPouchDto;
import e_one_dot.backend.dto.pouch.PouchResponse;
import e_one_dot.backend.repository.PouchRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PouchService {
    private final PouchRepository pouchRepository;
    private final ImageUrlUtil imageUrlUtil;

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
}
