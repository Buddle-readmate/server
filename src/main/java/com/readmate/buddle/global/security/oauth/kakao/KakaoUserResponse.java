package com.readmate.buddle.global.security.oauth.kakao;

import static com.readmate.buddle.domain.auth.exception.AuthErrorCode.AUTH_SOCIAL_LOGIN_FAILED;

import com.readmate.buddle.global.exception.BusinessException;

public record KakaoUserResponse(Long id) {

  public String toProviderId() {
    if (id == null) {
      throw new BusinessException(AUTH_SOCIAL_LOGIN_FAILED);
    }
    return String.valueOf(id);
  }
}
