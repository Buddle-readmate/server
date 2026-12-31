package com.readmate.buddle.global.security.oauth.kakao;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED;

import com.readmate.buddle.domain.user.entity.SocialProvider;
import com.readmate.buddle.global.security.oauth.SocialLoginClient;
import com.readmate.buddle.global.security.oauth.SocialLoginErrorHandler;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class KakaoLoginClient implements SocialLoginClient {

  private static final String TOKEN_URI = "https://kauth.kakao.com/oauth/token";
  private static final String USER_INFO_URI = "https://kapi.kakao.com/v2/user/me";
  private static final String BEARER_PREFIX = "Bearer ";

  private final RestClient restClient;
  private final KakaoProperties properties;

  public KakaoLoginClient(RestClient.Builder restClientBuilder, KakaoProperties properties) {
    this.restClient = restClientBuilder.build();
    this.properties = properties;
  }

  @Override
  public SocialProvider provider() {
    return SocialProvider.KAKAO;
  }

  @Override
  public String fetchProviderId(String authorizationCode, String requestedRedirectUri) {
    KakaoTokenResponse tokenResponse = requestToken(authorizationCode, requestedRedirectUri);
    KakaoUserResponse userResponse = requestUserInfo(tokenResponse.accessToken());
    return userResponse.toProviderId();
  }

  private KakaoTokenResponse requestToken(String authorizationCode, String requestedRedirectUri) {
    return restClient
        .post()
        .uri(TOKEN_URI)
        .contentType(APPLICATION_FORM_URLENCODED)
        .body(properties.toTokenRequestBody(authorizationCode, requestedRedirectUri))
        .retrieve()
        .onStatus(HttpStatusCode::isError, SocialLoginErrorHandler::handle)
        .body(KakaoTokenResponse.class);
  }

  private KakaoUserResponse requestUserInfo(String kakaoAccessToken) {
    return restClient
        .get()
        .uri(USER_INFO_URI)
        .header(AUTHORIZATION, BEARER_PREFIX + kakaoAccessToken)
        .retrieve()
        .onStatus(HttpStatusCode::isError, SocialLoginErrorHandler::handle)
        .body(KakaoUserResponse.class);
  }
}
