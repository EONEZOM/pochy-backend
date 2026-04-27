
package e_one_dot.backend.common.auth;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.repository.MemberRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;
import java.util.Date;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtTokenProvider {

    // 서버 시크릿 키
    @Value("${jwt.secret-key}")
    private String secretKey;

    // 토큰 유효 시간 = 30분
    private long accessTokenValidTime = /*30 * 60 * 1000L;*/ 30 * 60 * 10000000L;  //발급받기 귀찮아서 임시로 시간 늘려놨어요
    private long refreshTokenValidTime = 30 * 24 * 60 * 60 * 1000L;
    private final MemberRepository memberRepository;

    private Key getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // JWT 토큰 생성
    public String createToken(String member_id){
        Claims claims = Jwts.claims().setSubject(member_id);
        Date now = new Date();

        return Jwts.builder()
                .setClaims(claims) // 정보 저장
                .setIssuedAt(now) // 토큰 발행 시간 정보
                .setExpiration(new Date(now.getTime() + accessTokenValidTime)) // 만료 시간
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // 암호화 알고리즘과 비밀키
                .compact();
    }

    public String createRefreshToken(String memberPk) {
        Claims claims = Jwts.claims().setSubject(memberPk);
        Date now = new Date();
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + refreshTokenValidTime))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Authentication getAuthentication(String token){
            String memberEmail = this.getMemberPK(token);

        Member member = memberRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.MEMBER_NOT_FOUND));

        CustomUserDetails userDetails = new CustomUserDetails(member);

        return new UsernamePasswordAuthenticationToken(
                userDetails,  //사용자 정보
                null,           //인증 수단(JWT방식은 비워둠)
                userDetails.getAuthorities()  //권한
        );
    }


    // 토큰에서 회원 구분 정보 추출
    public String getMemberPK(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }


    // 토큰 만료일자 및 유효성 확인
    public boolean validateToken(String jwtToken) {
        try {
            log.info("토큰 검증 시작...");
            Jws<Claims> claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(jwtToken);
            return !claims.getBody().getExpiration().before(new Date());
        } catch (Exception e) {
            log.error("JWT 검증 실패: {}", e.getMessage());
            return false;
        }
    }
}

