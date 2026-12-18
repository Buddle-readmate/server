package com.readmate.buddle.domain.book.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.readmate.buddle.domain.book.client.BookApiProperties.Api;
import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse;
import com.readmate.buddle.domain.book.converter.BookConverter;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookPageCountResponse;
import com.readmate.buddle.global.config.BookApiClientConfig;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

// 실제 카카오·국립중앙도서관 API를 호출해서 키와 응답 형식이 맞는지 확인한다.
// application-book.yml에 키가 없으면(다른 팀원, CI) 자동으로 건너뛴다.
class BookApiRealCallTest {

  private static final String BOOK_CONFIG = "application-book.yml";
  private static final String SAMPLE_QUERY = "데미안";

  private static BookApiProperties properties;

  @BeforeAll
  static void loadProperties() {
    properties = new BookApiProperties(readApi("kakao"), readApi("nl"));
  }

  @Test
  void 카카오에서_실제로_책을_검색한다() {
    assumeTrue(!properties.kakao().key().isBlank(), "카카오 키가 없어서 건너뜀");
    KakaoBookClient client = new BookApiClientConfig().kakaoBookClient(properties);

    KakaoBookSearchResponse response = client.search(SAMPLE_QUERY, 1, 5);
    GetBookListResponse result = BookConverter.toBookListResponse(response, List.of());

    assertThat(result.books()).isNotEmpty();
    assertThat(result.books()).allSatisfy(book -> assertThat(book.title()).isNotBlank());
    assertThat(result.books()).anySatisfy(book -> assertThat(book.isbn()).hasSize(13));
  }

  @Test
  void 국중도에서_실제로_쪽수를_조회한다() {
    assumeTrue(!properties.kakao().key().isBlank(), "카카오 키가 없어서 건너뜀");
    assumeTrue(!properties.nl().key().isBlank(), "국중도 키가 없어서 건너뜀");
    String isbn = firstIsbnFromKakao();
    NlBookClient client = new BookApiClientConfig().nlBookClient(properties);

    GetBookPageCountResponse result =
        BookConverter.toPageCountResponse(isbn, client.findByIsbn(isbn));

    assertThat(result.isbn()).isEqualTo(isbn);
    System.out.println("[국중도] ISBN " + isbn + " 쪽수 = " + result.totalPage());
  }

  private static String firstIsbnFromKakao() {
    KakaoBookClient client = new BookApiClientConfig().kakaoBookClient(properties);
    GetBookListResponse result =
        BookConverter.toBookListResponse(client.search(SAMPLE_QUERY, 1, 5), List.of());
    return result.books().stream()
        .map(GetBookListResponse.BookItem::isbn)
        .filter(isbn -> isbn != null && isbn.length() == 13)
        .findFirst()
        .orElseThrow();
  }

  private static Api readApi(String name) {
    Properties yaml = readYaml();
    return new Api(
        yaml.getProperty("book-api." + name + ".base-url"),
        yaml.getProperty("book-api." + name + ".key", "").trim());
  }

  private static Properties readYaml() {
    ClassPathResource resource = new ClassPathResource(BOOK_CONFIG);
    if (!resource.exists()) {
      return new Properties();
    }
    YamlPropertiesFactoryBean factory = new YamlPropertiesFactoryBean();
    factory.setResources(resource);
    return factory.getObject();
  }
}
