package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.NicknameAdj;
import e_one_dot.backend.domain.entity.NicknameNoun;
import e_one_dot.backend.repository.AdjectiveRepository;
import e_one_dot.backend.repository.MemberRepository;
import e_one_dot.backend.repository.NounRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NicknameService {
    private final NounRepository nounRepository;
    private final AdjectiveRepository adjectiveRepository;
    private final MemberRepository memberRepository;

    public String generateRandomNickname() {
        String nickname;
        do {
            // 각 테이블에서 랜덤하게 엔티티 조회
            NicknameAdj randomAdj = adjectiveRepository.findRandomAdj();
            NicknameNoun randomNoun = nounRepository.findRandomNoun();

            int randomNum = (int)(Math.random() * 9000) + 1000;

            nickname = randomAdj.getAdj() + " "
                    + randomNoun.getNoun()
                    + randomNum;

        } while (memberRepository.existsByNickname(nickname)); // 중복 체크
        return nickname;
    }
}
