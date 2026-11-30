package com.readmate.buddle.domain.auth.service;

import static com.readmate.buddle.domain.auth.exception.AuthErrorCode.AUTH_INVALID_REFRESH_TOKEN;

import com.readmate.buddle.domain.auth.entity.RefreshToken;
import com.readmate.buddle.domain.auth.repository.RefreshTokenRepository;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.exception.BusinessException;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenManager {

  private final RefreshTokenRepository refreshTokenRepository;
  private final Duration refreshTokenExpiration;

  public RefreshTokenManager(
      RefreshTokenRepository refreshTokenRepository,
      @Value("${jwt.refresh-token-expiration}") Duration refreshTokenExpiration) {
    this.refreshTokenRepository = refreshTokenRepository;
    this.refreshTokenExpiration = refreshTokenExpiration;
  }

  public RefreshToken issue(UserId userId) {
    RefreshToken refreshToken = RefreshToken.generate();
    refreshTokenRepository.save(refreshToken, userId, refreshTokenExpiration);
    return refreshToken;
  }

  public UserId consume(String tokenValue) {
    validatePresent(tokenValue);
    Optional<UserId> userId = refreshTokenRepository.findAndDelete(tokenValue);
    return userId.orElseThrow(() -> new BusinessException(AUTH_INVALID_REFRESH_TOKEN));
  }

  public void delete(String tokenValue) {
    if (tokenValue == null) {
      return;
    }
    refreshTokenRepository.deleteById(tokenValue);
  }

  private static void validatePresent(String tokenValue) {
    if (tokenValue == null) {
      throw new BusinessException(AUTH_INVALID_REFRESH_TOKEN);
    }
  }
}
