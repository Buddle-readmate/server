package com.readmate.buddle.domain.book.client;

import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "book-api")
public record BookApiProperties(Api kakao, Api nl) {

  private static final String KAKAO_BASE_URL = "https://dapi.kakao.com";
  private static final String NL_BASE_URL = "https://www.nl.go.kr";

  public BookApiProperties {
    kakao = Api.withDefault(kakao, KAKAO_BASE_URL);
    nl = Api.withDefault(nl, NL_BASE_URL);
  }

  public record Api(String baseUrl, String key) {

    private static final String EMPTY_KEY = "";

    static Api withDefault(Api api, String defaultBaseUrl) {
      if (api == null) {
        return new Api(defaultBaseUrl, EMPTY_KEY);
      }
      return new Api(
          Objects.requireNonNullElse(api.baseUrl(), defaultBaseUrl),
          Objects.requireNonNullElse(api.key(), EMPTY_KEY));
    }
  }
}
