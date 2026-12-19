package com.readmate.buddle.global.security.oauth.kakao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.readmate.buddle.global.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KakaoUserResponseTest {

  @Test
  @DisplayName("카카오 회원번호를 문자열로 바꾼다")
  void convertIdToProviderId() {
    KakaoUserResponse response = new KakaoUserResponse(4012345678L);

    String providerId = response.toProviderId();

    assertThat(providerId).isEqualTo("4012345678");
  }

  @Test
  @DisplayName("회원번호가 없으면 소셜 로그인 실패 예외가 발생한다")
  void throwExceptionWhenIdIsNull() {
    KakaoUserResponse response = new KakaoUserResponse(null);

    assertThatThrownBy(response::toProviderId).isInstanceOf(BusinessException.class);
  }
}
