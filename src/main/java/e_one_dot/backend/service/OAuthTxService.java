package e_one_dot.backend.service;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.enums.JoinType;
import e_one_dot.backend.domain.enums.Role;
import e_one_dot.backend.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OAuthTxService {

    private final MemberRepository memberRepository;

    @Transactional
    public Member joinMember(String email, String nickname, String profileImage) {

        return memberRepository.save(Member.builder()
                .email(email)
                .nickname(nickname)
                .role(Role.USER)
                .joinType(JoinType.NAVER)
                .profileImgUrl(profileImage)
                .pushNotice(false)
                .build()
        );
    }
}
