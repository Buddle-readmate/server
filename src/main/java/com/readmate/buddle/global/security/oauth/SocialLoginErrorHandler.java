package com.readmate.buddle.global.security.oauth;

import static com.readmate.buddle.domain.auth.exception.AuthErrorCode.AUTH_SOCIAL_LOGIN_FAILED;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.readmate.buddle.global.exception.BusinessException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

@Slf4j
public final class SocialLoginErrorHandler {

  private SocialLoginErrorHandler() {}

  public static void handle(HttpRequest request, ClientHttpResponse response) throws IOException {
    URI requestUri = request.getURI();
    InputStream errorBody = response.getBody();
    String errorMessage = StreamUtils.copyToString(errorBody, UTF_8);
    log.warn("소셜 로그인 요청 실패 [{}]: {}", requestUri, errorMessage);
    throw new BusinessException(AUTH_SOCIAL_LOGIN_FAILED);
  }
}
