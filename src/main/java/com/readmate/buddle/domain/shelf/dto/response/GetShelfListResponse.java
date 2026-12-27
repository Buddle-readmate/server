package com.readmate.buddle.domain.shelf.dto.response;

import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import java.time.LocalDate;
import java.util.List;

public record GetShelfListResponse(List<ShelfItem> books) {

  public record ShelfItem(
      Long userBookId,
      Long bookId,
      String title,
      String author,
      String coverImageUrl,
      boolean isCustom,
      ReadingStatus readingStatus,
      int currentPage,
      int totalPage,
      int progressRate,
      LocalDate startedAt,
      LocalDate finishedAt) {
  }
}
