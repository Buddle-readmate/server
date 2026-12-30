package com.readmate.buddle.domain.readinglog.dto.response;

import java.time.LocalDate;
import java.util.List;

// 캘린더 날짜 상세: 그날 읽은 책과 읽은 범위 (기능 36)
public record GetReadingLogListResponse(LocalDate date, List<ReadingLogItem> logs) {

  public record ReadingLogItem(
      Long readingLogId,
      Long userBookId,
      String title,
      String author,
      String coverImageUrl,
      int startPage,
      int endPage,
      int totalPage) {
  }
}
