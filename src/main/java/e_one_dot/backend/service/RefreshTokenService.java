package e_one_dot.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final StringRedisTemplate redisTemplate;

    public void saveRefreshToken(String memberId, String refreshToken, long durationInDays) {
        // Redis에 저장 (Key: memberId, Value: Token)
        ValueOperations<String, String> values = redisTemplate.opsForValue();
        values.set(memberId, refreshToken, Duration.ofDays(durationInDays));
    }
    public String getRefreshToken(String memberId) {
        return redisTemplate.opsForValue().get(memberId);
    }

    public void deleteRefreshToken(String memberId) {
        redisTemplate.delete(memberId);
    }
}
