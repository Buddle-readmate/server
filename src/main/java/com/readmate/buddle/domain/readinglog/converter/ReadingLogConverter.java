package com.readmate.buddle.domain.readinglog.converter;

import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.readinglog.dto.response.GetBookReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetBookReadingLogListResponse.BookReadingLogItem;
import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse.CalendarBook;
import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse.CalendarDay;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogListResponse.ReadingLogItem;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogResponse;
import com.readmate.buddle.domain.readinglog.entity.ReadingLog;
import com.readmate.buddle.domain.shelf.entity.UserBook;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ReadingLogConverter {

  private ReadingLogConverter() {
  }

  public static GetReadingLogResponse toReadingLogResponse(ReadingLog readingLog) {
    UserBook userBook = readingLog.getUserBook();
    return new GetReadingLogResponse(readingLog.getId(), userBook.getId(),
        readingLog.getReadDate(), readingLog.getStartPage(), readingLog.getEndPage(),
        userBook.getCurrentPage(), userBook.getTotalPage(), userBook.progressRate(),
        userBook.getReadingStatus());
  }

  public static GetReadingLogListResponse toReadingLogListResponse(LocalDate date,
      List<ReadingLog> readingLogs) {
    return new GetReadingLogListResponse(date,
        readingLogs.stream().map(ReadingLogConverter::toReadingLogItem).toList());
  }

  // 기록은 날짜순으로 정렬돼 있으니 순서를 지키며 날짜별로 묶는다
  public static GetCalendarResponse toCalendarResponse(YearMonth yearMonth,
      List<ReadingLog> readingLogs, int finishedBookCount) {
    Map<LocalDate, List<CalendarBook>> booksByDate = readingLogs.stream()
        .collect(Collectors.groupingBy(ReadingLog::getReadDate, LinkedHashMap::new,
            Collectors.mapping(ReadingLogConverter::toCalendarBook, Collectors.toList())));
    List<CalendarDay> days = booksByDate.entrySet().stream()
        .map(entry -> new CalendarDay(entry.getKey(), entry.getValue()))
        .toList();
    return new GetCalendarResponse(yearMonth.toString(), sumReadPageCount(readingLogs),
        finishedBookCount, days);
  }

  public static GetBookReadingLogListResponse toBookReadingLogListResponse(UserBook userBook,
      List<ReadingLog> readingLogs) {
    return new GetBookReadingLogListResponse(userBook.getId(),
        readingLogs.stream().map(ReadingLogConverter::toBookReadingLogItem).toList());
  }

  private static int sumReadPageCount(List<ReadingLog> readingLogs) {
    return readingLogs.stream().mapToInt(ReadingLog::readPageCount).sum();
  }

  private static BookReadingLogItem toBookReadingLogItem(ReadingLog readingLog) {
    return new BookReadingLogItem(readingLog.getId(), readingLog.getReadDate(),
        readingLog.getStartPage(), readingLog.getEndPage(), readingLog.readPageCount());
  }

  private static ReadingLogItem toReadingLogItem(ReadingLog readingLog) {
    UserBook userBook = readingLog.getUserBook();
    Book book = userBook.getBook();
    return new ReadingLogItem(readingLog.getId(), userBook.getId(), book.getTitle(),
        book.getAuthor(), book.getCoverImageUrl(), readingLog.getStartPage(),
        readingLog.getEndPage(), userBook.getTotalPage());
  }

  private static CalendarBook toCalendarBook(ReadingLog readingLog) {
    UserBook userBook = readingLog.getUserBook();
    Book book = userBook.getBook();
    return new CalendarBook(userBook.getId(), book.getTitle(), book.getCoverImageUrl(),
        book.isCustom());
  }
}
