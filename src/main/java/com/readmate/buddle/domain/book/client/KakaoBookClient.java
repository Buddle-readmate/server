package com.readmate.buddle.domain.book.client;

import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse;
import com.readmate.buddle.domain.book.exception.BookErrorCode;
import com.readmate.buddle.global.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// 카카오(다음) 책 검색 API: https://developers.kakao.com/docs/latest/ko/daum-search/dev-guide#search-book
@Slf4j
public class KakaoBookClient {

  private static final String SEARCH_PATH = "/v3/search/book";

  private final RestClient restClient;

  public KakaoBookClient(RestClient restClient) {
    this.restClient = restClient;
  }

  public KakaoBookSearchResponse search(String query, int page, int size) {
    try {
      return restClient.get()
          .uri(uri -> uri.path(SEARCH_PATH)
              .queryParam("query", query)
              .queryParam("page", page)
              .queryParam("size", size)
              .build())
          .retrieve()
          .body(KakaoBookSearchResponse.class);
    } catch (RestClientException exception) {
      log.warn("카카오 책 검색 API 호출 실패: {}", exception.getMessage());
      throw new BusinessException(BookErrorCode.BOOK_EXTERNAL_API_UNAVAILABLE);
    }
  }
}
