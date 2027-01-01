package com.readmate.buddle.domain.readinglog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.readmate.buddle.domain.book.client.KakaoBookClient;
import com.readmate.buddle.domain.book.client.NlBookClient;
import com.readmate.buddle.domain.book.dto.request.CreateBookRequest;
import com.readmate.buddle.domain.book.service.impl.BookServiceImpl;
import com.readmate.buddle.domain.readinglog.dto.request.CreateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.request.UpdateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogResponse;
import com.readmate.buddle.domain.readinglog.repository.ReadingLogRepository;
import com.readmate.buddle.domain.readinglog.service.impl.ReadingLogServiceImpl;
import com.readmate.buddle.domain.shelf.dto.request.CreateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.request.UpdateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse;
import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.service.impl.ShelfServiceImpl;
import com.readmate.buddle.global.config.JpaAuditingConfig;
import com.readmate.buddle.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

// 책 등록 → 책장 담기 → 독서기록 → 캘린더 흐름을 H2 DB로 확인한다
@DataJpaTest
@Import({BookServiceImpl.class, ShelfServiceImpl.class, ReadingLogServiceImpl.class,
    JpaAuditingConfig.class})
class ReadingFlowServiceTest {

  private static final Long ME = 1L;
  private static final Long FRIEND = 2L;
  private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);
  private static final LocalDate NOV_2 = LocalDate.of(2026, 11, 2);
  private static final LocalDate NOV_3 = LocalDate.of(2026, 11, 3);
  private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Asia/Seoul"));

  @Autowired
  private BookServiceImpl bookService;
  @Autowired
  private ShelfServiceImpl shelfService;
  @Autowired
  private ReadingLogServiceImpl readingLogService;
  @Autowired
  private ReadingLogRepository readingLogRepository;

  @MockitoBean
  private KakaoBookClient kakaoBookClient;
  @MockitoBean
  private NlBookClient nlBookClient;

  @Test
  void 같은_ISBN은_한_번만_등록된다() {
    Long first = bookService.createBook(ME, searched("9788937460449")).bookId();
    Long second = bookService.createBook(FRIEND, searched("9788937460449")).bookId();

    assertThat(second).isEqualTo(first);
  }

  @Test
  void 직접_등록한_책은_남이_책장에_담을_수_없다() {
    Long customBookId = bookService.createBook(ME, custom()).bookId();

    assertThatThrownBy(() -> shelfService.createShelf(FRIEND, shelfRequest(customBookId)))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name()).isEqualTo("BOOK_NOT_FOUND");
  }

  @Test
  void 같은_책은_책장에_한_번만_담긴다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    shelfService.createShelf(ME, shelfRequest(bookId));

    assertThatThrownBy(() -> shelfService.createShelf(ME, shelfRequest(bookId)))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name()).isEqualTo("SHELF_BOOK_ALREADY_EXISTS");
  }

  @Test
  void 남의_책장_책은_찾을_수_없다() {
    Long userBookId = myUserBook(100);

    assertThatThrownBy(() -> shelfService.getShelf(FRIEND, userBookId))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name()).isEqualTo("SHELF_BOOK_NOT_FOUND");
  }

  @Test
  void 같은_날_다시_기록하면_덮어쓴다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 30);
    GetReadingLogResponse response = record(userBookId, NOV_1, 40);

    assertThat(readingLogRepository.count()).isEqualTo(1);
    assertThat(response.currentPage()).isEqualTo(40);
    assertThat(response.progressRate()).isEqualTo(40);
  }

  @Test
  void 지난_날짜를_기록해도_진도는_가장_최근_기록_기준이다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_3, 80);
    GetReadingLogResponse response = record(userBookId, NOV_1, 20);

    assertThat(response.currentPage()).isEqualTo(80);
  }

  @Test
  void 마지막_쪽을_기록하면_완독되고_줄이면_다시_읽는_중이다() {
    Long userBookId = myUserBook(100);
    GetReadingLogResponse finished = record(userBookId, NOV_1, 100);
    assertThat(finished.readingStatus()).isEqualTo(ReadingStatus.FINISHED);

    GetReadingLogResponse reopened = readingLogService.updateReadingLog(ME,
        finished.readingLogId(), new UpdateReadingLogRequest(1, 90));
    assertThat(reopened.readingStatus()).isEqualTo(ReadingStatus.READING);
  }

  @Test
  void 방_기록으로_오늘_기록을_늘려도_시작_쪽은_그대로다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    Long userBookId = shelfService.createShelf(ME, shelfRequest(bookId)).userBookId();
    record(userBookId, TODAY, 20, 40);
    readingLogService.recordRoomPage(ME, bookId, 60);

    assertThat(readingLogService.getBookReadingLogList(ME, userBookId).logs())
        .extracting("startPage", "endPage").containsExactly(tuple(20, 60));
  }

  @Test
  void 수동으로_완독한_책은_진도가_줄지_않으면_완독을_유지한다() {
    Long userBookId = myUserBook(100);
    Long readingLogId = record(userBookId, NOV_1, 1, 40).readingLogId();
    shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(ReadingStatus.FINISHED, null, null, null));

    GetReadingLogResponse response = readingLogService.updateReadingLog(ME, readingLogId,
        new UpdateReadingLogRequest(2, 40));
    assertThat(response.readingStatus()).isEqualTo(ReadingStatus.FINISHED);
  }

  @Test
  void 수동으로_완독한_책도_진도가_줄면_다시_읽는_중이다() {
    Long userBookId = myUserBook(100);
    Long readingLogId = record(userBookId, NOV_1, 1, 40).readingLogId();
    shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(ReadingStatus.FINISHED, null, null, null));

    GetReadingLogResponse response = readingLogService.updateReadingLog(ME, readingLogId,
        new UpdateReadingLogRequest(1, 30));
    assertThat(response.readingStatus()).isEqualTo(ReadingStatus.READING);
  }

  @Test
  void 기록을_지우면_진도를_다시_계산한다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 30);
    Long latestId = record(userBookId, NOV_2, 60).readingLogId();

    readingLogService.deleteReadingLog(ME, latestId);
    assertThat(shelfService.getShelf(ME, userBookId).currentPage()).isEqualTo(30);
  }

  @Test
  void 기록을_모두_지우면_진도가_0이_된다() {
    Long userBookId = myUserBook(100);
    Long logId = record(userBookId, NOV_1, 30).readingLogId();

    readingLogService.deleteReadingLog(ME, logId);
    assertThat(shelfService.getShelf(ME, userBookId).currentPage()).isZero();
  }

  @Test
  void 총_쪽수를_넘는_기록은_막는다() {
    Long userBookId = myUserBook(100);

    assertThatThrownBy(() -> record(userBookId, NOV_1, 101))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name()).isEqualTo("READING_LOG_INVALID_PAGE");
  }

  @Test
  void 남의_기록은_수정할_수_없다() {
    Long logId = record(myUserBook(100), NOV_1, 30).readingLogId();

    assertThatThrownBy(() -> readingLogService.updateReadingLog(FRIEND, logId,
        new UpdateReadingLogRequest(1, 40)))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name()).isEqualTo("READING_LOG_NOT_FOUND");
  }

  @Test
  void 월별_캘린더는_날짜별로_묶는다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 10);
    record(userBookId, NOV_3, 30);

    GetCalendarResponse calendar = readingLogService.getCalendar(ME, "2026-11");

    assertThat(calendar.yearMonth()).isEqualTo("2026-11");
    assertThat(calendar.days()).extracting("date").containsExactly(NOV_1, NOV_3);
    assertThat(readingLogService.getReadingLogList(ME, "2026-11-03").logs())
        .singleElement().extracting("endPage").isEqualTo(30);
  }

  @Test
  void 방_기록은_진도보다_클_때만_반영한다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    Long userBookId = shelfService.createShelf(ME, shelfRequest(bookId)).userBookId();
    readingLogService.recordRoomPage(ME, bookId, 50);
    readingLogService.recordRoomPage(ME, bookId, 20);

    assertThat(shelfService.getShelf(ME, userBookId).currentPage()).isEqualTo(50);
    assertThat(readingLogRepository.findAll()).singleElement()
        .satisfies(log -> assertThat(log.getStartPage()).isEqualTo(1))
        .satisfies(log -> assertThat(log.getEndPage()).isEqualTo(50));
  }

  @Test
  void 방_기록은_이전_진도_다음_쪽부터_오늘_기록으로_남기고_같은_날엔_끝_쪽을_늘린다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    Long userBookId = shelfService.createShelf(ME, shelfRequest(bookId)).userBookId();
    record(userBookId, NOV_1, 1, 30);
    readingLogService.recordRoomPage(ME, bookId, 50);
    readingLogService.recordRoomPage(ME, bookId, 70);

    assertThat(readingLogService.getBookReadingLogList(ME, userBookId).logs())
        .extracting("readDate", "startPage", "endPage")
        .containsExactly(tuple(TODAY, 31, 70), tuple(NOV_1, 1, 30));
    assertThat(shelfService.getShelf(ME, userBookId).currentPage()).isEqualTo(70);
  }

  @Test
  void 시작_쪽이_끝_쪽보다_크면_막는다() {
    Long userBookId = myUserBook(100);

    assertThatThrownBy(() -> record(userBookId, NOV_1, 30, 20))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("READING_LOG_INVALID_PAGE");
  }

  @Test
  void 오늘_이후_날짜에는_기록할_수_없다() {
    Long userBookId = myUserBook(100);
    LocalDate tomorrow = LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(1);

    assertThatThrownBy(() -> record(userBookId, tomorrow, 1, 10))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("READING_LOG_FUTURE_DATE");
  }

  @Test
  void 책별_독서기록은_최근_날짜부터_읽은_쪽수와_함께_준다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 1, 20);
    record(userBookId, NOV_3, 21, 45);

    assertThat(readingLogService.getBookReadingLogList(ME, userBookId).logs())
        .extracting("readDate", "readPageCount")
        .containsExactly(tuple(NOV_3, 25), tuple(NOV_1, 20));
  }

  @Test
  void 월_리포트는_그달_읽은_쪽수와_완독_권수를_준다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 1, 40);
    record(userBookId, NOV_2, 41, 100);

    GetCalendarResponse calendar = readingLogService.getCalendar(ME, "2026-11");

    assertThat(calendar.readPageCount()).isEqualTo(100);
    assertThat(calendar.finishedBookCount()).isEqualTo(1);
    assertThat(readingLogService.getCalendar(ME, "2026-10").finishedBookCount()).isZero();
  }

  @Test
  void 다_읽은_책은_완독한_연도로_거를_수_있다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 1, 100);

    assertThat(shelfService.getShelfList(ME, null, 2026).books()).hasSize(1);
    assertThat(shelfService.getShelfList(ME, null, 2025).books()).isEmpty();
  }

  @Test
  void 직접_등록한_책은_등록자만_제목과_저자를_바꿀_수_있다() {
    Long customBookId = bookService.createBook(ME, custom()).bookId();
    Long userBookId = shelfService.createShelf(ME, shelfRequest(customBookId)).userBookId();

    GetShelfResponse response = shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(null, 200, "고친 제목", null));

    assertThat(response.book().title()).isEqualTo("고친 제목");
    assertThat(response.book().author()).isEqualTo("김작가");
    assertThat(response.totalPage()).isEqualTo(200);
  }

  @Test
  void 검색한_책은_제목과_저자를_바꿀_수_없다() {
    Long userBookId = myUserBook(100);

    assertThatThrownBy(() -> shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(null, null, "고친 제목", null)))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("BOOK_NOT_EDITABLE");
  }

  @Test
  void 책_검색_첫_페이지에는_내가_직접_등록한_책만_함께_나온다() {
    bookService.createBook(ME, custom());
    bookService.createBook(FRIEND, new CreateBookRequest(null, "독립출판물 2", "남작가", null, null));

    assertThat(bookService.getBookList(ME, "독립", 1, 10).customBooks())
        .extracting("title").containsExactly("독립출판물");
    assertThat(bookService.getBookList(ME, "독립", 2, 10).customBooks()).isEmpty();
  }

  @Test
  void 읽는_중이_아닌_책은_오늘_기록하기를_할_수_없다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    Long userBookId = shelfService.createShelf(ME,
        new CreateShelfRequest(bookId, ReadingStatus.WANT_TO_READ, 100)).userBookId();

    assertThatThrownBy(() -> record(userBookId, NOV_1, 10))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("READING_LOG_NOT_READING");
  }

  @Test
  void 쪽수가_1보다_작으면_막는다() {
    Long userBookId = myUserBook(100);

    assertThatThrownBy(() -> record(userBookId, NOV_1, 0))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("READING_LOG_INVALID_PAGE");
  }

  @Test
  void 총_쪽수가_1보다_작으면_책장에_담을_수_없다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();

    assertThatThrownBy(() -> shelfService.createShelf(ME,
        new CreateShelfRequest(bookId, ReadingStatus.READING, 0)))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("SHELF_INVALID_TOTAL_PAGE");
  }

  @Test
  void 캘린더_날짜_형식이_틀리면_막는다() {
    assertThatThrownBy(() -> readingLogService.getCalendar(ME, "2026/11"))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("CALENDAR_INVALID_DATE");
    assertThatThrownBy(() -> readingLogService.getReadingLogList(ME, "11-03"))
        .isInstanceOf(BusinessException.class)
        .extracting(exception -> ((BusinessException) exception).errorCode().name())
        .isEqualTo("CALENDAR_INVALID_DATE");
  }

  @Test
  void 책장에서_지우면_독서기록도_지워진다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_1, 30);

    shelfService.deleteShelf(ME, userBookId);
    assertThat(readingLogRepository.count()).isZero();
  }

  @Test
  void 상태를_완독으로_바꾸면_완독일이_채워진다() {
    Long userBookId = myUserBook(100);

    GetShelfResponse response = shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(ReadingStatus.FINISHED, null, null, null));
    assertThat(response.finishedAt()).isNotNull();
    assertThat(shelfService.getShelfList(ME, ReadingStatus.FINISHED, null).books()).hasSize(1);
  }

  @Test
  void 읽는_중으로_바꾸면_그날이_시작일이_된다() {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    Long userBookId = shelfService.createShelf(ME,
        new CreateShelfRequest(bookId, ReadingStatus.WANT_TO_READ, 100)).userBookId();
    assertThat(shelfService.getShelf(ME, userBookId).startedAt()).isNull();

    GetShelfResponse response = shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(ReadingStatus.READING, null, null, null));

    assertThat(response.startedAt()).isEqualTo(LocalDate.now(ZoneId.of("Asia/Seoul")));
  }

  @Test
  void 기록하면_가장_이른_기록_날짜가_시작일이_된다() {
    Long userBookId = myUserBook(100);
    record(userBookId, NOV_2, 1, 20);
    record(userBookId, NOV_1, 1, 10);

    assertThat(shelfService.getShelf(ME, userBookId).startedAt()).isEqualTo(NOV_1);
  }

  @Test
  void 읽고_싶은_책으로_돌리면_시작일이_지워진다() {
    Long userBookId = myUserBook(100);

    GetShelfResponse response = shelfService.updateShelf(ME, userBookId,
        new UpdateShelfRequest(ReadingStatus.WANT_TO_READ, null, null, null));

    assertThat(response.startedAt()).isNull();
  }

  private Long myUserBook(int totalPage) {
    Long bookId = bookService.createBook(ME, searched("9788937460449")).bookId();
    return shelfService.createShelf(ME,
        new CreateShelfRequest(bookId, ReadingStatus.READING, totalPage)).userBookId();
  }

  // 1쪽부터 page까지 읽은 기록
  private GetReadingLogResponse record(Long userBookId, LocalDate date, int page) {
    return record(userBookId, date, 1, page);
  }

  private GetReadingLogResponse record(Long userBookId, LocalDate date, int startPage,
      int endPage) {
    return readingLogService.createReadingLog(ME,
        new CreateReadingLogRequest(userBookId, date, startPage, endPage));
  }

  private static CreateBookRequest searched(String isbn) {
    return new CreateBookRequest(isbn, "데미안", "헤르만 헤세", "민음사", "https://thumb.example/a.jpg");
  }

  private static CreateBookRequest custom() {
    return new CreateBookRequest(null, "독립출판물", "김작가", null, null);
  }

  private static CreateShelfRequest shelfRequest(Long bookId) {
    return new CreateShelfRequest(bookId, ReadingStatus.READING, 100);
  }
}
