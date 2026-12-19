package com.readmate.buddle.domain.book.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// 국립중앙도서관 ISBN 서지정보 응답 중 쪽수(PAGE)만 받는다
@JsonIgnoreProperties(ignoreUnknown = true)
public record NlBookResponse(List<Doc> docs) {

  // PAGE는 "320 p." 같은 문자열로 오고, 최근 책이나 독립출판물은 비어 있을 수 있다
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Doc(@JsonProperty("PAGE") String page) {
  }
}
