package com.readmate.buddle.global.config;

import com.readmate.buddle.domain.book.client.BookApiProperties;
import com.readmate.buddle.domain.book.client.KakaoBookClient;
import com.readmate.buddle.domain.book.client.NlBookClient;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(BookApiProperties.class)
public class BookApiClientConfig {

  // 외부 API가 멈춰도 서버 스레드가 오래 묶이지 않도록 짧게 잡는다
  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
  private static final Duration READ_TIMEOUT = Duration.ofSeconds(3);
  private static final String KAKAO_AUTH_PREFIX = "KakaoAK ";

  @Bean
  public KakaoBookClient kakaoBookClient(BookApiProperties properties) {
    RestClient restClient = RestClient.builder()
        .baseUrl(properties.kakao().baseUrl())
        .requestFactory(timeoutRequestFactory())
        .defaultHeader(HttpHeaders.AUTHORIZATION, KAKAO_AUTH_PREFIX + properties.kakao().key())
        .build();
    return new KakaoBookClient(restClient);
  }

  @Bean
  public NlBookClient nlBookClient(BookApiProperties properties) {
    RestClient restClient = RestClient.builder()
        .baseUrl(properties.nl().baseUrl())
        .requestFactory(timeoutRequestFactory())
        .build();
    return new NlBookClient(restClient, properties.nl().key());
  }

  private SimpleClientHttpRequestFactory timeoutRequestFactory() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(CONNECT_TIMEOUT);
    factory.setReadTimeout(READ_TIMEOUT);
    return factory;
  }
}
