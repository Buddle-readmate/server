package com.readmate.buddle.domain.shelf.dto.response;

import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import java.time.LocalDate;
import java.util.List;

public record GetShelfResponse(
    Long userBookId,
    BookInfo book,
    ReadingStatus readingStatus,
    int currentPage,
    int totalPage,
    int progressRate,
    LocalDate startedAt,
    LocalDate finishedAt,
    List<RoomInfo> rooms) {

  public record BookInfo(
      Long bookId,
      String isbn,
      String title,
      String author,
      String publisher,
      String coverImageUrl,
      boolean isCustom) {
  }

  // 이 책이 있는 내 교환독서 방 (방 담당과 형식 협의 필요)
  public record RoomInfo(Long roomId, String name, boolean isClosed) {
  }
}
