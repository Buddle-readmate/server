package com.readmate.buddle.domain.readinglog.dto.response;

import java.time.LocalDate;
import java.util.List;

// 월별 캘린더: 날짜 칸마다 그날 읽은 책 표지 (기능 41, 88). 기록이 없는 날은 빠진다.
// 월 독서 리포트 (기능 86): 그달 읽은 쪽수, 그달 완독한 책 권수
// TODO: 방 도메인이 생기면 그달 참여한 교환독서 수를 추가한다 (기능 86)
public record GetCalendarResponse(
    String yearMonth,
    int readPageCount,
    int finishedBookCount,
    List<CalendarDay> days) {

  public record CalendarDay(LocalDate date, List<CalendarBook> books) {
  }

  public record CalendarBook(
      Long userBookId,
      String title,
      String coverImageUrl,
      boolean isCustom) {
  }
}
