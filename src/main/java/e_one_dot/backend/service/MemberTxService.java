package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.dto.profile.ProfileRequest;
import e_one_dot.backend.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class MemberTxService {
    private final MemberRepository memberRepository;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public void setProfile(Member member, String newKey, ProfileRequest.UpdateProfileDto request) {
        Member findMember = memberRepository.findById(member.getMember_id())
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));

        if (newKey != null) {
            findMember.setProfileImgUrl(newKey);
        }

        //닉네임 중복 검사
        if (!findMember.getNickname().equals(request.getNickname()) && memberRepository.existsByNickname(request.getNickname())) {
            throw new BusinessBaseException(ErrorCode.MEMBER_NICKNAME_EXISTS);
        }
        //이메일 중복 검사
        if (!findMember.getEmail().equals(request.getEmail()) && memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessBaseException(ErrorCode.MEMBER_EMAIL_EXISTS);
        }

        findMember.setNickname(request.getNickname());
        findMember.setEmail(request.getEmail());
    }

    @Transactional
    public String withdrawTransaction(Long memberId) {
        long withdrawTime = new Date().getTime();

        // 회원 존재 여부 확인
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));
        String email = member.getEmail();

        // Redis에서 리프레시 토큰 삭제 (로그아웃 효과)
        refreshTokenService.deleteRefreshToken(member.getEmail());

        member.withdraw(withdrawTime);
        return email;
    }
}
