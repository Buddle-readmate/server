package com.readmate.buddle.domain.auth.repository;

import com.readmate.buddle.domain.auth.entity.RefreshToken;
import com.readmate.buddle.domain.user.entity.UserId;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

  private static final String KEY_PREFIX = "refreshToken:";

  private final StringRedisTemplate redisTemplate;

  private static final RedisScript<String> GET_AND_DELETE_SCRIPT =
      new DefaultRedisScript<>(
          "local value = redis.call('GET', KEYS[1]) "
              + "if value then redis.call('DEL', KEYS[1]) end "
              + "return value",
          String.class);

  public void save(RefreshToken refreshToken, UserId userId, Duration expiration) {
    ValueOperations<String, String> operations = redisTemplate.opsForValue();
    operations.set(createKey(refreshToken.token()), userId.asText(), expiration);
  }

  public Optional<UserId> findAndDelete(String tokenValue) {
    List<String> keys = List.of(createKey(tokenValue));
    String userIdText = redisTemplate.execute(GET_AND_DELETE_SCRIPT, keys);
    return Optional.ofNullable(userIdText).map(Long::valueOf).map(UserId::new);
  }

  public void deleteById(String tokenValue) {
    redisTemplate.delete(createKey(tokenValue));
  }

  public boolean existsById(String tokenValue) {
    Boolean exists = redisTemplate.hasKey(createKey(tokenValue));
    return Boolean.TRUE.equals(exists);
  }

  private static String createKey(String tokenValue) {
    return KEY_PREFIX + tokenValue;
  }
}
