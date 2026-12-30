package com.readmate.buddle.domain.shelf;

import static org.assertj.core.api.Assertions.assertThat;

import com.readmate.buddle.domain.book.client.KakaoBookClient;
import com.readmate.buddle.domain.book.client.NlBookClient;
import com.readmate.buddle.domain.book.dto.request.CreateBookRequest;
import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.book.event.BookUserWithdrawnListener;
import com.readmate.buddle.domain.book.repository.BookRepository;
import com.readmate.buddle.domain.book.service.impl.BookServiceImpl;
import com.readmate.buddle.domain.readinglog.dto.request.CreateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.repository.ReadingLogRepository;
import com.readmate.buddle.domain.readinglog.service.impl.ReadingLogServiceImpl;
import com.readmate.buddle.domain.shelf.dto.request.CreateShelfRequest;
import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.event.ShelfUserWithdrawnListener;
import com.readmate.buddle.domain.shelf.repository.UserBookRepository;
import com.readmate.buddle.domain.shelf.service.impl.ShelfServiceImpl;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.event.UserWithdrawnEvent;
import com.readmate.buddle.global.config.JpaAuditingConfig;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

// 회원 탈퇴 (기능 4): 장원의 UserServiceImpl.withdraw()가 발행하는 UserWithdrawnEvent를 받으면
// 탈퇴한 회원의 책장·독서기록이 지워지는지 확인한다. (이벤트 발행 자체는 장원의 UserServiceImplTest가 확인)
@DataJpaTest
@Import({BookServiceImpl.class, ShelfServiceImpl.class, ReadingLogServiceImpl.class,
    ShelfUserWithdrawnListener.class, BookUserWithdrawnListener.class, JpaAuditingConfig.class})
class UserWithdrawCleanupTest {

  private static final Long ME = 1L;
  private static final Long FRIEND = 2L;
  private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);
  private static final LocalDate NOV_2 = LocalDate.of(2026, 11, 2);

  @Autowired
  private ApplicationEventPublisher eventPublisher;
  @Autowired
  private BookServiceImpl bookService;
  @Autowired
  private ShelfServiceImpl shelfService;
  @Autowired
  private ReadingLogServiceImpl readingLogService;
  @Autowired
  private BookRepository bookRepository;
  @Autowired
  private UserBookRepository userBookRepository;
  @Autowired
  private ReadingLogRepository readingLogRepository;
  @Autowired
  private EntityManager entityManager;

  @MockitoBean
  private KakaoBookClient kakaoBookClient;
  @MockitoBean
  private NlBookClient nlBookClient;

  @Test
  void 탈퇴하면_내_책장과_독서기록만_지워진다() {
    Long bookId = bookService.createBook(ME, searched()).bookId();
    readBook(ME, bookId);
    readBook(FRIEND, bookId);

    withdraw(ME);

    assertThat(userBookRepository.findAllByUserIdOrderByUpdatedAtDesc(ME)).isEmpty();
    assertThat(userBookRepository.findAllByUserIdOrderByUpdatedAtDesc(FRIEND)).hasSize(1);
    assertThat(readingLogRepository.count()).isEqualTo(2);
  }

  @Test
  void 탈퇴해도_직접_등록한_책은_남고_등록자만_비워진다() {
    Long customBookId = bookService.createBook(ME, custom()).bookId();

    withdraw(ME);

    Book book = bookRepository.findById(customBookId).orElseThrow();
    assertThat(book.getRegisteredUserId()).isNull();
    assertThat(book.isCustom()).isTrue();
  }

  @Test
  void 남이_직접_등록한_책은_그대로다() {
    Long friendBookId = bookService.createBook(FRIEND, custom()).bookId();

    withdraw(ME);

    assertThat(bookRepository.findById(friendBookId).orElseThrow().getRegisteredUserId())
        .isEqualTo(FRIEND);
  }

  private void withdraw(Long userId) {
    eventPublisher.publishEvent(new UserWithdrawnEvent(new UserId(userId)));
    entityManager.flush();
    entityManager.clear();
  }

  // 책장에 담고 이틀 동안 기록한다 (독서기록 2개)
  private void readBook(Long userId, Long bookId) {
    Long userBookId = shelfService.createShelf(userId,
        new CreateShelfRequest(bookId, ReadingStatus.READING, 100)).userBookId();
    readingLogService.createReadingLog(userId, new CreateReadingLogRequest(userBookId, NOV_1, 1, 10));
    readingLogService.createReadingLog(userId, new CreateReadingLogRequest(userBookId, NOV_2, 11, 20));
  }

  private static CreateBookRequest searched() {
    return new CreateBookRequest("9788937460449", "데미안", "헤르만 헤세", "민음사", null);
  }

  private static CreateBookRequest custom() {
    return new CreateBookRequest(null, "독립출판물", "김작가", null, null);
  }
}
