package com.readmate.buddle.domain.book.dto.response;

import java.util.List;

// 카카오 검색 결과(books)와, 내가 직접 등록한 책 중 검색어에 맞는 책(customBooks, 첫 페이지에만)
public record GetBookListResponse(List<BookItem> books, List<CustomBookItem> customBooks,
    boolean isEnd) {

  // 검색 결과 한 권. 쪽수는 카카오가 주지 않아서 없다(책 선택 후 쪽수 조회 API로 받는다)
  public record BookItem(
      String isbn,
      String title,
      String author,
      String publisher,
      String coverImageUrl) {
  }

  // 직접 등록한 책은 이미 DB에 있으므로 bookId로 바로 책장에 담을 수 있다 (기능 26)
  public record CustomBookItem(
      Long bookId,
      String title,
      String author) {
  }
}
