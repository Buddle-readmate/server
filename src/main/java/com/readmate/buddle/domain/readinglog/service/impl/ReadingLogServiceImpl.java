package com.readmate.buddle.domain.readinglog.service.impl;

import static com.readmate.buddle.domain.readinglog.exception.ReadingLogErrorCode.CALENDAR_INVALID_DATE;
import static com.readmate.buddle.domain.readinglog.exception.ReadingLogErrorCode.READING_LOG_CONFLICT;
import static com.readmate.buddle.domain.readinglog.exception.ReadingLogErrorCode.READING_LOG_FUTURE_DATE;
import static com.readmate.buddle.domain.readinglog.exception.ReadingLogErrorCode.READING_LOG_INVALID_PAGE;
import static com.readmate.buddle.domain.readinglog.exception.ReadingLogErrorCode.READING_LOG_NOT_FOUND;
import static com.readmate.buddle.domain.readinglog.exception.ReadingLogErrorCode.READING_LOG_NOT_READING;
import static com.readmate.buddle.domain.shelf.exception.ShelfErrorCode.SHELF_BOOK_NOT_FOUND;

import com.readmate.buddle.domain.readinglog.converter.ReadingLogConverter;
import com.readmate.buddle.domain.readinglog.dto.request.CreateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.request.UpdateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.response.GetBookReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogResponse;
import com.readmate.buddle.domain.readinglog.entity.ReadingLog;
import com.readmate.buddle.domain.readinglog.repository.ReadingLogRepository;
import com.readmate.buddle.domain.readinglog.service.ReadingLogService;
import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.entity.UserBook;
import com.readmate.buddle.domain.shelf.repository.UserBookRepository;
import com.readmate.buddle.domain.shelf.service.ShelfService;
import com.readmate.buddle.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingLogServiceImpl implements ReadingLogService {

  private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
  private static final int MIN_PAGE = 1;
  private static final int NEXT_PAGE = 1;

  private final ReadingLogRepository readingLogRepository;
  private final UserBookRepository userBookRepository;
  private final ShelfService shelfService;

  @Override
  @Transactional
  public GetReadingLogResponse createReadingLog(Long userId, CreateReadingLogRequest request) {
    UserBook userBook = shelfService.getMyUserBook(userId, request.userBookId());
    validateReading(userBook);
    validateRange(userBook, request.startPage(), request.endPage());
    LocalDate readDate = Objects.requireNonNullElseGet(request.readDate(), this::today);
    validateNotFuture(readDate);
    ReadingLog readingLog = saveOrOverwrite(userBook, readDate, request.startPage(),
        request.endPage());
    userBook.startReadingOn(readDate);
    recalculateProgress(userBook);
    return ReadingLogConverter.toReadingLogResponse(readingLog);
  }

  @Override
  @Transactional
  public GetReadingLogResponse updateReadingLog(Long userId, Long readingLogId,
      UpdateReadingLogRequest request) {
    ReadingLog readingLog = getMyReadingLog(userId, readingLogId);
    validateRange(readingLog.getUserBook(), request.startPage(), request.endPage());
    readingLog.overwrite(request.startPage(), request.endPage());
    recalculateProgress(readingLog.getUserBook());
    return ReadingLogConverter.toReadingLogResponse(readingLog);
  }

  @Override
  @Transactional
  public void deleteReadingLog(Long userId, Long readingLogId) {
    ReadingLog readingLog = getMyReadingLog(userId, readingLogId);
    UserBook userBook = readingLog.getUserBook();
    readingLogRepository.delete(readingLog);
    readingLogRepository.flush();
    recalculateProgress(userBook);
  }

  @Override
  public GetReadingLogListResponse getReadingLogList(Long userId, String date) {
    LocalDate readDate = parseDate(date);
    return ReadingLogConverter.toReadingLogListResponse(readDate,
        readingLogRepository.findCalendarLogs(userId, readDate, readDate));
  }

  @Override
  public GetBookReadingLogListResponse getBookReadingLogList(Long userId, Long userBookId) {
    UserBook userBook = shelfService.getMyUserBook(userId, userBookId);
    return ReadingLogConverter.toBookReadingLogListResponse(userBook,
        readingLogRepository.findAllByUserBookOrderByReadDateDesc(userBook));
  }

  @Override
  public GetCalendarResponse getCalendar(Long userId, String yearMonth) {
    YearMonth month = parseYearMonth(yearMonth);
    LocalDate startDate = month.atDay(1);
    LocalDate endDate = month.atEndOfMonth();
    long finishedBookCount = userBookRepository.countByUserIdAndReadingStatusAndFinishedAtBetween(
        userId, ReadingStatus.FINISHED, startDate, endDate);
    return ReadingLogConverter.toCalendarResponse(month,
        readingLogRepository.findCalendarLogs(userId, startDate, endDate),
        Math.toIntExact(finishedBookCount));
  }

  // 방 기록으로 진도가 오르면 오늘 독서기록(이전 진도+1 ~ 방 기록 쪽)을 남긴다 (기능 34)
  @Override
  @Transactional
  public void recordRoomPage(Long userId, Long bookId, int page) {
    UserBook userBook = userBookRepository.findByUserIdAndBookId(userId, bookId)
        .orElseThrow(() -> new BusinessException(SHELF_BOOK_NOT_FOUND));
    if (page <= userBook.getCurrentPage()) {
      return;
    }
    saveOrExtend(userBook, today(), page);
    recalculateProgress(userBook);
  }

  // 그날 기록이 있으면 끝 쪽을 늘리고, 없으면 이전 진도+1 ~ page 범위로 새로 남긴다
  private void saveOrExtend(UserBook userBook, LocalDate readDate, int page) {
    int startPage = userBook.getCurrentPage() + NEXT_PAGE;
    readingLogRepository.findByUserBookAndReadDate(userBook, readDate)
        .ifPresentOrElse(
            readingLog -> readingLog.extendTo(page),
            () -> saveUnique(ReadingLog.create(userBook, readDate, startPage, page)));
  }

  private ReadingLog saveOrOverwrite(UserBook userBook, LocalDate readDate, int startPage,
      int endPage) {
    Optional<ReadingLog> existing = readingLogRepository.findByUserBookAndReadDate(userBook,
        readDate);
    existing.ifPresent(readingLog -> readingLog.overwrite(startPage, endPage));
    return existing.orElseGet(() -> saveUnique(
        ReadingLog.create(userBook, readDate, startPage, endPage)));
  }

  // 같은 책·같은 날 첫 기록이 동시에 저장되면 하나는 고유 제약에 걸린다
  private ReadingLog saveUnique(ReadingLog readingLog) {
    try {
      return readingLogRepository.saveAndFlush(readingLog);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException(READING_LOG_CONFLICT);
    }
  }

  // 진도 = 가장 최근 날짜 기록의 끝 쪽. 지난 날짜를 고치거나 지워도 진도가 맞게 유지된다
  private void recalculateProgress(UserBook userBook) {
    readingLogRepository.findFirstByUserBookOrderByReadDateDesc(userBook)
        .ifPresentOrElse(
            latest -> userBook.recordPage(latest.getEndPage(), latest.getReadDate()),
            userBook::clearProgress);
  }

  private ReadingLog getMyReadingLog(Long userId, Long readingLogId) {
    return readingLogRepository.findByIdAndUserBookUserId(readingLogId, userId)
        .orElseThrow(() -> new BusinessException(READING_LOG_NOT_FOUND));
  }

  // 오늘 기록하기·지난 날짜 기록 추가는 읽는 중인 책을 골라서 한다 (기능 53, 87)
  private void validateReading(UserBook userBook) {
    if (userBook.getReadingStatus() != ReadingStatus.READING) {
      throw new BusinessException(READING_LOG_NOT_READING);
    }
  }

  // 1 ≤ 시작 쪽 ≤ 끝 쪽 ≤ 내 총 쪽수 (요구사항 명세서)
  private void validateRange(UserBook userBook, int startPage, int endPage) {
    if (startPage < MIN_PAGE || startPage > endPage || endPage > userBook.getTotalPage()) {
      throw new BusinessException(READING_LOG_INVALID_PAGE);
    }
  }

  // 지난 날짜에는 기록을 추가할 수 있지만 오늘 이후에는 할 수 없다 (기능 87)
  private void validateNotFuture(LocalDate readDate) {
    if (readDate.isAfter(today())) {
      throw new BusinessException(READING_LOG_FUTURE_DATE);
    }
  }

  private LocalDate parseDate(String date) {
    try {
      return LocalDate.parse(date);
    } catch (DateTimeParseException | NullPointerException exception) {
      throw new BusinessException(CALENDAR_INVALID_DATE);
    }
  }

  private YearMonth parseYearMonth(String yearMonth) {
    try {
      return YearMonth.parse(yearMonth);
    } catch (DateTimeParseException | NullPointerException exception) {
      throw new BusinessException(CALENDAR_INVALID_DATE);
    }
  }

  private LocalDate today() {
    return LocalDate.now(SEOUL);
  }
}
