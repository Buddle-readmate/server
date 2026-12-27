package com.readmate.buddle.domain.book.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// 카카오 책 검색 응답 중 우리가 쓰는 필드만 받는다
@JsonIgnoreProperties(ignoreUnknown = true)
public record KakaoBookSearchResponse(Meta meta, List<Document> documents) {

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Meta(@JsonProperty("is_end") boolean isEnd) {
  }

  // isbn은 "10자리 13자리"처럼 공백으로 두 개가 붙어서 온다
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Document(
      String title,
      List<String> authors,
      String publisher,
      String isbn,
      String thumbnail) {
  }
}
