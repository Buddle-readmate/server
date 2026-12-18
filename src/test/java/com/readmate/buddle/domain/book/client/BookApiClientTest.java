package com.readmate.buddle.domain.book.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.startsWith;

import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse;
import com.readmate.buddle.domain.book.client.dto.NlBookResponse;
import com.readmate.buddle.domain.book.exception.BookErrorCode;
import com.readmate.buddle.global.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class BookApiClientTest {

  private static final String KAKAO_JSON = """
      {"meta":{"is_end":true,"total_count":1,"pageable_count":1},
       "documents":[{"title":"demian","authors":["hesse"],"publisher":"minumsa",
       "isbn":"8937460440 9788937460449","thumbnail":"https://thumb.example/a.jpg",
       "price":10000}]}
      """;

  private static final String NL_JSON = """
      {"PAGE_NO":"1","TOTAL_COUNT":"1",
       "docs":[{"TITLE":"demian","EA_ISBN":"9788937460449","PAGE":"254 p."}]}
      """;

  @Test
  void 카카오_검색_응답을_받는다() {
    RestClient.Builder builder = RestClient.builder().baseUrl("https://dapi.kakao.com");
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    KakaoBookClient client = new KakaoBookClient(builder.build());
    server.expect(requestTo(startsWith("https://dapi.kakao.com/v3/search/book")))
        .andExpect(method(HttpMethod.GET))
        .andExpect(queryParam("query", "demian"))
        .andRespond(withSuccess(KAKAO_JSON, MediaType.APPLICATION_JSON));

    KakaoBookSearchResponse response = client.search("demian", 1, 10);

    assertThat(response.documents()).singleElement()
        .satisfies(document -> assertThat(document.isbn()).isEqualTo("8937460440 9788937460449"));
    server.verify();
  }

  @Test
  void 국중도_쪽수_응답을_받는다() {
    RestClient.Builder builder = RestClient.builder().baseUrl("https://www.nl.go.kr");
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    NlBookClient client = new NlBookClient(builder.build(), "test-key");
    server.expect(requestTo(startsWith("https://www.nl.go.kr/seoji/SearchApi.do")))
        .andExpect(queryParam("isbn", "9788937460449"))
        .andExpect(queryParam("result_style", "json"))
        .andRespond(withSuccess(NL_JSON, MediaType.APPLICATION_JSON));

    NlBookResponse response = client.findByIsbn("9788937460449");

    assertThat(response.docs()).singleElement()
        .satisfies(doc -> assertThat(doc.page()).isEqualTo("254 p."));
    server.verify();
  }

  @Test
  void 외부_API가_실패하면_BusinessException으로_바꾼다() {
    RestClient.Builder builder = RestClient.builder().baseUrl("https://dapi.kakao.com");
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    KakaoBookClient client = new KakaoBookClient(builder.build());
    server.expect(requestTo(startsWith("https://dapi.kakao.com/v3/search/book")))
        .andRespond(withServerError());

    assertThatThrownBy(() -> client.search("demian", 1, 10))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode())
        .isEqualTo(BookErrorCode.BOOK_EXTERNAL_API_UNAVAILABLE);
  }
}
