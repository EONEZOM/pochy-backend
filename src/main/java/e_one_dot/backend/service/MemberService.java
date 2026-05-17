package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.common.auth.JwtTokenProvider;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.enums.JoinType;
import e_one_dot.backend.domain.enums.Role;
import e_one_dot.backend.dto.MemberAuthResponse;
import e_one_dot.backend.dto.oauth.KakaoUserInfoResponseDto;
import e_one_dot.backend.dto.profile.ProfileRequest;
import e_one_dot.backend.dto.profile.ProfileResponse;
import e_one_dot.backend.repository.MemberRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import e_one_dot.backend.service.image.ProfileDefaultImageService;
import e_one_dot.backend.service.oauth.NaverReissueClient;
import e_one_dot.backend.service.oauth.NaverUnlinkClient;
import e_one_dot.backend.service.s3.S3UtilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

import static e_one_dot.backend.service.OAuthService.NAVER_REFRESH;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {
    private final MemberRepository memberRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final NicknameService nicknameService;
    private final RefreshTokenService refreshTokenService;
    private final S3UtilService s3UtilService;
    private final MemberTxService memberTxService;
    private final ProfileDefaultImageService defaultImageService;
    private final ImageUrlUtil imageUrlUtil;
    private final NaverReissueClient naverReissueClient;
    private final NaverUnlinkClient naverUnlinkClient;

    private static final String PROFILE_DIRECTORY = "profile_img";
    private final RedisTemplate<String, String> redisStringTemplate;

    @Value("${naver.oauth.client-id}")
    private String clientId;

    @Value("${naver.oauth.client-secret}")
    private String clientSecret;

    @Transactional
    public MemberAuthResponse verifyAndRegister(String token) {
        log.info("검증 시도하는 토큰: {}", token);

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7).trim();

            // JWT에서 이메일 추출(유효성 검증 포함)
            if (!jwtTokenProvider.validateToken(token)) {  //Bearer랑 공백 제거해줘야 검증 가능
                throw new BusinessBaseException(ErrorCode.MEMBER_JWT_TOKEN_INVALID);
            }
        }

        // 토큰에서 이메일(pk) 추출
        String email = jwtTokenProvider.getMemberPK(token);

        // 가입 여부 확인 및 처리
        // flag를 사용하여 신규 가입자인지 판별
        boolean[] isNew = {false};

        // DB 저장 로직
        Member member = memberRepository.findByEmail(email)
                .orElseGet(() -> {
                    isNew[0] = true; // 신규 가입임을 표시
                    String nickname = nicknameService.generateRandomNickname();
                    String imageUrl = defaultImageService.getRandomImage();
                    return memberRepository.save(Member.builder()
                            .email(email)
                            .nickname(nickname)
                            .profileImgUrl(imageUrl)
                            .role(Role.GUEST)
                            .joinType(JoinType.GENERAL)
                            .build());
                });

        // 서비스용 실제 Access Token 생성 (로그인 처리)
        String accessToken = jwtTokenProvider.createToken(member.getEmail());
        String refreshToken = jwtTokenProvider.createRefreshToken(member.getEmail());

        // Redis에 리프레시 토큰 저장 (30일)
        refreshTokenService.saveRefreshToken(member.getEmail(), refreshToken, 30);

        return MemberAuthResponse.builder()
                .email(member.getEmail())
                .nickname(member.getNickname())
                .isNewMember(isNew[0]) // 여기서 구분
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public void updateNickname(String email, String newNickname) {
        // 닉네임 중복 체크
        if (memberRepository.existsByNickname(newNickname)) {
            throw new BusinessBaseException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }

        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));

        member.setNickname(newNickname);

        // 닉네임 설정 확인 후 GUEST -> USER로 변경
        if (member.getRole() == Role.GUEST) {
            member.setRole(Role.USER);
        }
    }

    // 이메일로 회원 엔티티를 찾아주는 메서드
    @Transactional(readOnly = true)
    public Member findByEmail(String email) {
        return memberRepository.findByEmail(email).orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return memberRepository.existsByEmail(email);
    }

    // 카카오 로그인
    @Transactional
    public MemberAuthResponse loginOrSignupWithKakao(KakaoUserInfoResponseDto userInfo) {
        // 새 회원인지 체크용
        boolean[] isNew = {false};

        // userInfo에서 이메일을 가져와
        String kakaoEmail = userInfo.getKakao_account().getEmail();
        if (kakaoEmail == null) {
            kakaoEmail = "KAKAO_" + userInfo.getId() + "@temp.com"; // 임시 이메일 생성
        }
        // 람다식에서 쓰기 위해 상수화 시켜
        final String email = kakaoEmail;

        // DB에서 조회해서 계정을 가져와. 근데 없으면 가입시켜
        // 이메일 가입자와 동일하다면 다 스킵해
        Member member = memberRepository.findBySocialIdAndJoinType(userInfo.getId(), JoinType.KAKAO)
                .orElseGet(() -> {

                    // 이메일로 기존 일반 회원인지 확인
                    return memberRepository.findByEmail(email)
                            .map(existingMember -> {
                                if (existingMember.getSocialId() == null) {
                                    existingMember.setSocialId(userInfo.getId());
                                    existingMember.setJoinType(JoinType.KAKAO);
                                }
                                return existingMember;
                            })
                            .orElseGet(() -> {
                                isNew[0] = true;
                                // 랜덤 닉네임 가져와
                                String nickname = nicknameService.generateRandomNickname();
                                String profileUrl = userInfo.getKakao_account().getProfile().getProfile_image_url();
                                //이미지 없으면 기본 이미지 저장
                                if (profileUrl == null || profileUrl.isBlank()) {
                                    profileUrl = defaultImageService.getRandomImage();
                                }
                                // 멤버로 저장해
                                return memberRepository.save(Member.builder()
                                        .socialId(userInfo.getId())
                                        .email(email)
                                        .nickname(nickname)
                                        .profileImgUrl(profileUrl)
                                        .role(Role.GUEST) // 처음엔 GUEST로 시작해서 닉네임 설정 유도
                                        .joinType(JoinType.KAKAO)
                                        .pushNotice(true)
                                        .build());
                            });
                });

        // 서비스용 토큰 생성 및 로그인 처리
        String accessToken = jwtTokenProvider.createToken(member.getEmail());
        String refreshToken = jwtTokenProvider.createRefreshToken(member.getEmail());

        // Redis에 리프레시 토큰 저장
        refreshTokenService.saveRefreshToken(member.getEmail(), refreshToken, 30);

        return MemberAuthResponse.builder()
                .email(member.getEmail())
                .nickname(member.getNickname())
                .isNewMember(isNew[0])
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    // 회원 탈퇴
    public void withdraw(Long memberId) {
        String email = memberTxService.withdrawTransaction(memberId);  //네이버 API 호출과 트랜잭션 분리

        //redis에 네이버 토큰 있으면 연동 해제, 없으면 그냥 냅두기(UX를 해치지 않기 위해)
        String key = NAVER_REFRESH + email;
        if (redisStringTemplate.hasKey(key)) {
            String refreshToken;
            String accessToken;
            try {
                refreshToken = redisStringTemplate.opsForValue().get(key);
                accessToken = naverReissueClient.reissue("refresh_token", clientId, clientSecret, refreshToken).getAccessToken();
                naverUnlinkClient.unlink(clientId, clientSecret, accessToken, "delete");  //네이버 로그인 연동 해제
                redisStringTemplate.delete(key);  //토큰 삭제
            } catch (Exception e) {
                log.error("네이버 unlink 실패 - memberId: {}, email: {}", memberId, email, e);  //ux를 해치지 않기 위해 예외 안던짐
            }
        }
    }

    @Transactional(readOnly = true)
    public boolean isWithdrawn(String email) {
        return memberRepository.findByEmail(email).map(member -> !member.isActive()).orElse(false);
    }

    /**
     * 마이 프로필 조회
     */
    @Transactional(readOnly = true)
    public ProfileResponse.ProfileDto getMyProfile(Member member) {
        Member findMember = memberRepository.findById(member.getMember_id())
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));

        return ProfileResponse.ProfileDto.builder()
                .profileImageUrl(imageUrlUtil.getCdnUrl(findMember.getProfileImgUrl()))
                .nickname(findMember.getNickname())
                .email(findMember.getEmail())
                .build();
    }

    /**
     * 마이 프로필 수정
     */
    public void updateMyProfile(Member member, MultipartFile profileImage, ProfileRequest.UpdateProfileDto request) {
        String newKey = null;
        String oldKey = member.getProfileImgUrl();
        if (profileImage != null) {
            newKey = s3UtilService.upload(profileImage, PROFILE_DIRECTORY); // 먼저 업로드
        }
        try {
            memberTxService.setProfile(member, newKey, request);
            // DB 성공 후에 기존 이미지 삭제
            if (profileImage != null && oldKey != null) {
                s3UtilService.delete(oldKey);
            }
        } catch (Exception e) {
            if (newKey != null) s3UtilService.delete(newKey); // DB 실패 시 새 이미지 롤백
            throw e;
        }
    }
}
