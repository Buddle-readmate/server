package com.readmate.buddle.domain.readinglog.dto.response;

import java.time.LocalDate;
import java.util.List;

// 책 상세 "내 독서 기록" 탭: 이 책을 날짜별로 어디부터 어디까지 읽었는지 (기능 85). 최근 날짜부터
public record GetBookReadingLogListResponse(Long userBookId, List<BookReadingLogItem> logs) {

  public record BookReadingLogItem(
      Long readingLogId,
      LocalDate readDate,
      int startPage,
      int endPage,
      int readPageCount) {
  }
}
