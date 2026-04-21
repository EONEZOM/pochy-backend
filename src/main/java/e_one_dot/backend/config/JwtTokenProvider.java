
package e_one_dot.backend.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // 서버 시크릿 키
    @Value("${jwt.secret-key}")
    private String secretKey;

    // 토큰 유효 시간 = 30분
    private long tokenValidTime = 30 * 60 * 1000L;

    // JWT 토큰 생성
    public String createToken(String member_id){
        Claims claims = Jwts.claims().setSubject(member_id);
        Date now = new Date();

        return Jwts.builder()
                .setClaims(claims) // 정보 저장
                .setIssuedAt(now) // 토큰 발행 시간 정보
                .setExpiration(new Date(now.getTime() + tokenValidTime)) // 만료 시간
                .signWith(SignatureAlgorithm.HS256, secretKey)  // 암호화 알고리즘과 비밀키
                .compact();
    }


    public Authentication getAuthentication(String token){
            String memberEmail = this.getMemberPK(token);

            return new UsernamePasswordAuthenticationToken(memberEmail, "",
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
        }


    // 토큰에서 회원 구분 정보 추출
    public String getMemberPK(String token) {
        return Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token).getBody().getSubject();
    }

    // 토큰 만료일자 및 유효성 확인
    public boolean validateToken(String jwtToken) {
        try {
            Jws<Claims> claims = Jwts.parser().setSigningKey(secretKey).parseClaimsJws(jwtToken);
            return !claims.getBody().getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}

