package e_one_dot.backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class MagicLinkService {

    private final JavaMailSender mailSender;

    // 보안을 위해 실제 환경에서는 설정 파일(yml)에서 관리하세요.
    @Value("${jwt.secret-key}")
    private String secretKey;

    private final long EXPIRATION_TIME = 5 * 60 * 1000; // 5분

    public void sendMagicLink(String email) {
        // 1. JWT 생성
        String token = Jwts.builder()
                .setSubject(email)
                .claim("type", "MAGIC_LINK") // 용도 명시
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        // 2. 링크 생성 (프론트엔드 주소 혹은 백엔드 직접 호출 주소)
        String magicLink = "http://localhost:8080/api/auth/verify-magic-link?token=" + token;

        // 3. 이메일 발송
        sendEmail(email, magicLink);
    }

    private void sendEmail(String to, String link) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("[서비스명] 로그인 매직 링크입니다.");
        message.setText("아래 링크를 클릭하면 로그인이 완료됩니다. 링크는 5분간 유효합니다.\n" + link);

        mailSender.send(message);
    }

    public String verifyMagicLink(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes()))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String type = claims.get("type", String.class);
            if (!"MAGIC_LINK".equals(type)) {
                throw new RuntimeException("잘못된 토큰 타입입니다.");
            }

            // 토큰의 주인(이메일) 반환
            return claims.getSubject();
        } catch (Exception e) {
            throw new RuntimeException("유효하지 않거나 만료된 링크입니다.");
        }
    }
}
