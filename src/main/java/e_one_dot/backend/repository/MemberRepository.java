package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.enums.JoinType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    // 이메일로 회원 찾기(매직 링크 검증 시 사용)
    Optional<Member> findByEmail(String email);

    Optional<Member> findBySocialIdAndJoinType(Long socialId, JoinType joinType);

    // 닉네임 중복 여부 확인(닉네임 설정 시 사용)
    boolean existsByNickname(String nickname);

    // 이메일 존재 여부 확인(필요 시)
    boolean existsByEmail(String email);
}
