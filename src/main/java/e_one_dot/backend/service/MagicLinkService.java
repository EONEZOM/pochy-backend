package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
@RequiredArgsConstructor // final 필드의 생성자 자동 생성기
public class MagicLinkService {

    // JavaMailSender는 인터페이스임
    // send()라는 메서드를 만들어야 함
    // Gradle의 boot-starter-mail 라이브러리 추가로
    // 스프링이 알아서 JavaMailSenderImpl라는 구현체 클래스를 만들어 줌
    // JavaMailSender 인터페이스를 토대로 만들어진 구현체가 JavaMailSenderImpl이기 때문에
    // 자동으로 mailSender에 들어가는 것임.
    private final JavaMailSender mailSender;

    // 보안을 위해 실제 환경에서는 설정 파일(yml)에서 관리하세요.
    @Value("${jwt.secret-key}")
    private String secretKey;

    private String generateToken(String email, long expirationTime, String type) {
        return Jwts.builder()
                .setSubject(email)
                .claim("type", type)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact(); // 압축하여 토큰 완성
    }

    // jwt 토큰과 매직 링크 생성 메서드(5분 토큰)
    public void sendMagicLink(String email) {
        // 1. JWT 생성
        String token = generateToken(email, 5 * 60 * 1000, "MAGIC_LINK");

        // 2. 링크 생성 (프론트엔드 주소 혹은 백엔드 직접 호출 주소)
        String magicLink = "https://pochy.vercel.app/api/auth/verify-magic-link?token=" + token;

        // 3. 이메일 발송
        sendEmail(email, magicLink);
    }

    // 재 로그인용 토큰
    public String createAccessToken(String email) {
        return generateToken(email, 30 * 60 * 1000, "ACCESS_TOKEN");
    }

    // 메일 발송 메서드
    private void sendEmail(String email, String link) {
        MimeMessage message = mailSender.createMimeMessage();

        try {
            // 두 번째 인자 true는 멀티파트(이미지, HTML 등) 메시지를 사용하겠다는 의미
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email);
            helper.setSubject("[포치] 로그인 링크가 도착했어요!");

            // HTML 내용 작성 (버튼 스타일 포함)
            String htmlContent = "<div style='text-align: center; padding: 20px; font-family: sans-serif;'>" +
                    "<h2>안녕하세요, 포치(Pochy)입니다!</h2>" +
                    "<p style='margin-bottom: 24px;'>아래 버튼을 클릭하면 로그인이 완료됩니다.<br>버튼은 <b>5분간</b> 유효합니다.</p>" +

                    // 버튼 시작
                    "<a href='" + link + "' style='" +
                    "display: inline-block; " + // flex 대신 이메일 호환성이 좋은 inline-block 사용
                    "height: 40px; " +          // 상하 padding 포함하여 전체 높이 약 56px 맞춤
                    "padding: 8px 32px; " +     // 좌우 패딩을 넓혀서 타원형 강조
                    "line-height: 40px; " +     // 텍스트 수직 중앙 정렬
                    "text-align: center; " +
                    "text-decoration: none; " +
                    "border-radius: 100px; " +  // 완전 둥근 모서리
                    "background-color: #FF93DB; " +
                    "color: white; " +
                    "font-weight: bold; " +
                    "box-shadow: 0px 9px 15px rgba(0, 0, 0, 0.15); " + // 일부 최신 메일함에서 지원
                    "filter: drop-shadow(0px 9px 15px rgba(0,0,0,0.15));'>" + // 호환성 보강용
                    "로그인하기" +
                    "</a>" +
                    "</div>";

            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new BusinessBaseException(ErrorCode.BAD_REQUEST);
        }
        /*SimpleMailMessage message = new SimpleMailMessage(); // Plain Text 메일 봉투 준비
        message.setTo(email); // 수신자 설정
        message.setSubject("[포치] 로그인 링크가 도착했어요!"); // 메일 제목
        message.setText("안녕하세요, 포치(Pochi)입니다! 버튼은 5분간 유효합니다.\n" + link); // 메일 내용

        mailSender.send(message); // 발송*/
    }

    //
    public String verifyMagicLink(String token) {
        try {
            Claims claims = Jwts.parserBuilder() // 토큰 해석기 설정
                    .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes())) // 검증용 키 설정
                    .build() // 해석기 생성
                    .parseClaimsJws(token) // 토큰 해석 및 검증
                    .getBody(); // 내용물 꺼내기

            // type이 MAGIC_LINK가 아닐 경우 잘못된 토큰임
            String type = claims.get("type", String.class);
            if (!"MAGIC_LINK".equals(type)) {
                throw new BusinessBaseException(ErrorCode.MEMBER_JWT_TOKEN_INVALID);
            }

            // 토큰의 주인(이메일) 반환
            return claims.getSubject();
        } catch (Exception e) {
            throw new BusinessBaseException(ErrorCode.MEMBER_JWT_TOKEN_INVALID);
        }
    }
}
