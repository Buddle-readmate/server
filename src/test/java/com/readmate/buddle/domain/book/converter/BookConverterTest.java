package com.readmate.buddle.domain.book.converter;

import static org.assertj.core.api.Assertions.assertThat;

import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse;
import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse.Document;
import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse.Meta;
import com.readmate.buddle.domain.book.client.dto.NlBookResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

class BookConverterTest {

  @Test
  void ISBN이_두개면_13자리를_고른다() {
    assertThat(BookConverter.extractIsbn("8932473901 9788932473901")).isEqualTo("9788932473901");
  }

  @Test
  void ISBN이_하나만_오면_그걸_쓴다() {
    assertThat(BookConverter.extractIsbn(" 8932473901")).isEqualTo("8932473901");
    assertThat(BookConverter.extractIsbn("9788932473901 ")).isEqualTo("9788932473901");
  }

  @Test
  void ISBN이_비어있으면_null이다() {
    assertThat(BookConverter.extractIsbn("")).isNull();
    assertThat(BookConverter.extractIsbn(null)).isNull();
  }

  @Test
  void 쪽수_문자열에서_숫자만_꺼낸다() {
    assertThat(BookConverter.parsePage("320 p.")).isEqualTo(320);
    assertThat(BookConverter.parsePage("320")).isEqualTo(320);
  }

  @Test
  void 쪽수가_없으면_null이다() {
    assertThat(BookConverter.parsePage("")).isNull();
    assertThat(BookConverter.parsePage(null)).isNull();
    assertThat(BookConverter.toPageCountResponse("9788932473901", new NlBookResponse(List.of()))
        .totalPage()).isNull();
  }

  @Test
  void 카카오_응답을_우리_형식으로_바꾼다() {
    Document document = new Document("데미안", List.of("헤르만 헤세", "전영애"), "민음사",
        "8937460440 9788937460449", "https://thumb.example/demian.jpg");
    KakaoBookSearchResponse response = new KakaoBookSearchResponse(new Meta(false),
        List.of(document));

    GetBookListResponse result = BookConverter.toBookListResponse(response, List.of());

    assertThat(result.isEnd()).isFalse();
    assertThat(result.books()).singleElement().satisfies(book -> {
      assertThat(book.isbn()).isEqualTo("9788937460449");
      assertThat(book.author()).isEqualTo("헤르만 헤세, 전영애");
      assertThat(book.coverImageUrl()).isEqualTo("https://thumb.example/demian.jpg");
    });
  }

  @Test
  void 응답이_비어있으면_빈_목록이다() {
    GetBookListResponse result = BookConverter.toBookListResponse(null, List.of());

    assertThat(result.books()).isEmpty();
    assertThat(result.isEnd()).isTrue();
  }
}
