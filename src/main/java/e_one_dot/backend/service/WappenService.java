package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Wappen;
import e_one_dot.backend.dto.wappen.WappenResponse;
import e_one_dot.backend.repository.WappenRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WappenService {
    private final WappenRepository wappenRepository;
    private final ImageUrlUtil imageUrlUtil;

    /**
     * 와펜 목록 조회
     */
    public WappenResponse.WappenListDto getWappenList(Pageable pageable) {
        Slice<Wappen> wappensSlice = wappenRepository.findWappenList(pageable);
        List<WappenResponse.WappenDto> wappens = wappensSlice.map(wappen -> WappenResponse.WappenDto.builder()
                        .wappenId(wappen.getId())
                        .imageUrl(imageUrlUtil.getCdnUrl(wappen.getImageUrl()))
                        .build()
                ).toList();

        return WappenResponse.WappenListDto.builder()
                .wappens(wappens)
                .hasNext(wappensSlice.hasNext())
                .build();
    }
}
