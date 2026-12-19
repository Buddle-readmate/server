package com.readmate.buddle.domain.book.client;

import com.readmate.buddle.domain.book.client.dto.NlBookResponse;
import com.readmate.buddle.domain.book.exception.BookErrorCode;
import com.readmate.buddle.global.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// 국립중앙도서관 ISBN 서지정보 API: https://www.nl.go.kr/NL/contents/N31101030500.do
@Slf4j
public class NlBookClient {

  private static final String SEARCH_PATH = "/seoji/SearchApi.do";
  private static final String RESULT_STYLE = "json";
  private static final int FIRST_PAGE = 1;
  private static final int ONE_RESULT = 1;

  private final RestClient restClient;
  private final String certKey;

  public NlBookClient(RestClient restClient, String certKey) {
    this.restClient = restClient;
    this.certKey = certKey;
  }

  public NlBookResponse findByIsbn(String isbn) {
    try {
      return restClient.get()
          .uri(uri -> uri.path(SEARCH_PATH)
              .queryParam("cert_key", certKey)
              .queryParam("result_style", RESULT_STYLE)
              .queryParam("page_no", FIRST_PAGE)
              .queryParam("page_size", ONE_RESULT)
              .queryParam("isbn", isbn)
              .build())
          .retrieve()
          .body(NlBookResponse.class);
    } catch (RestClientException exception) {
      log.warn("국립중앙도서관 API 호출 실패: {}", exception.getMessage());
      throw new BusinessException(BookErrorCode.BOOK_EXTERNAL_API_UNAVAILABLE);
    }
  }
}
