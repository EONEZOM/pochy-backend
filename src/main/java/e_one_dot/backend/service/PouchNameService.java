package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.PouchName;
import e_one_dot.backend.dto.PouchNameDTO;
import e_one_dot.backend.repository.PouchNameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PouchNameService {

    private final PouchNameRepository pouchNameRepository;

    /*
    * 랜덤으로 3개의 파우치 이름을 가져와 DTO로 변환
    * */
    public PouchNameDTO.PouchNameListDto getRandomPouchNames() {
        // Repository에서 랜덤 엔티티 3개를 가져옵니다.
        List<PouchName> randomEntities = pouchNameRepository.findRandomNames();

        // 엔티티 리스트를 PouchNameResponseDto 리스트로 변환
        List<PouchNameDTO.PouchNameResponseDto> responseDtos = randomEntities.stream()
                .map(entity -> PouchNameDTO.PouchNameResponseDto.builder()
                        .id(entity.getId())
                        .name(entity.getName())
                        .build())
                .collect(Collectors.toList());

        // 최종적으로 리스트를 감싸는 ListDto에 담아 반환
        return PouchNameDTO.PouchNameListDto.builder()
                .names(responseDtos)
                .build();
    }
}
