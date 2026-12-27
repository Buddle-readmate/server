package com.readmate.buddle.global.security.oauth.kakao;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "oauth.kakao")
public record KakaoProperties(
    @NotBlank String clientId, @NotBlank String clientSecret, @NotBlank String redirectUri) {

  private static final String GRANT_TYPE = "authorization_code";

  public MultiValueMap<String, String> toTokenRequestBody(String authorizationCode) {
    MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
    body.add("grant_type", GRANT_TYPE);
    body.add("client_id", clientId);
    body.add("client_secret", clientSecret);
    body.add("redirect_uri", redirectUri);
    body.add("code", authorizationCode);
    return body;
  }
}
