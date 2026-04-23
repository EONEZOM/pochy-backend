package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Nickname_adj;
import e_one_dot.backend.domain.entity.Nickname_noun;
import e_one_dot.backend.repository.AdjectiveRepository;
import e_one_dot.backend.repository.NounRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NicknameService {
    private final NounRepository nounRepository;
    private final AdjectiveRepository adjectiveRepository;

    public String generateRandomNickname() {
        // 각 테이블에서 랜덤하게 엔티티 조회
        Nickname_adj randomAdj = adjectiveRepository.findRandomAdj();
        Nickname_noun randomNoun = nounRepository.findRandomNoun();

        // 자바 변수에 저장 및 조합
        String nickname = randomAdj.getWord() + " " + randomNoun.getWord();

        return nickname;
    }
}
