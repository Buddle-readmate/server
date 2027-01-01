package com.readmate.buddle.domain.shelf.service.impl;

import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.domain.readinglog.repository.ReadingLogRepository;
import com.readmate.buddle.domain.shelf.converter.ShelfConverter;
import com.readmate.buddle.domain.shelf.dto.request.CreateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.request.UpdateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.response.CreateShelfResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfListResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse;
import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.entity.UserBook;
import com.readmate.buddle.domain.shelf.exception.ShelfErrorCode;
import com.readmate.buddle.domain.shelf.repository.UserBookRepository;
import com.readmate.buddle.domain.shelf.service.ShelfService;
import com.readmate.buddle.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShelfServiceImpl implements ShelfService {

  private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
  private static final int MIN_TOTAL_PAGE = 1;

  private final UserBookRepository userBookRepository;
  private final ReadingLogRepository readingLogRepository;
  private final BookService bookService;

  @Override
  @Transactional
  public CreateShelfResponse createShelf(Long userId, CreateShelfRequest request) {
    validateTotalPage(request.totalPage());
    validateNotOnShelf(userId, request.bookId());
    Book book = bookService.getSelectableBook(userId, request.bookId());
    UserBook userBook = UserBook.create(userId, book, request.readingStatus(),
        request.totalPage(), today());
    return ShelfConverter.toCreateShelfResponse(saveUnique(userBook));
  }

  @Override
  public GetShelfResponse getShelf(Long userId, Long userBookId) {
    return ShelfConverter.toShelfResponse(getMyUserBook(userId, userBookId));
  }

  @Override
  public GetShelfListResponse getShelfList(Long userId, ReadingStatus status, Integer year) {
    if (year != null) {
      return ShelfConverter.toShelfListResponse(findFinishedIn(userId, Year.of(year)));
    }
    return ShelfConverter.toShelfListResponse(findShelf(userId, status));
  }

  @Override
  @Transactional
  public GetShelfResponse updateShelf(Long userId, Long userBookId,
      UpdateShelfRequest request) {
    UserBook userBook = getMyUserBook(userId, userBookId);
    bookService.updateCustomBook(userId, userBook.getBook(), request.title(), request.author());
    changeTotalPage(userBook, request.totalPage());
    if (request.readingStatus() != null) {
      userBook.changeStatus(request.readingStatus(), today());
    }
    return ShelfConverter.toShelfResponse(userBook);
  }

  // TODO: 방 도메인이 생기면 참여 중인 방이 있는지 확인하고 SHELF_BOOK_IN_ROOM으로 막는다 (기능 58)
  // TODO(확인 필요): 책장에서 지우면 그 책의 독서기록도 함께 지운다
  @Override
  @Transactional
  public void deleteShelf(Long userId, Long userBookId) {
    UserBook userBook = getMyUserBook(userId, userBookId);
    readingLogRepository.deleteAllByUserBook(userBook);
    userBookRepository.delete(userBook);
  }

  // 독서기록이 책장을 참조하므로 독서기록을 먼저 지운다
  @Override
  @Transactional
  public void deleteAllByUser(Long userId) {
    readingLogRepository.deleteAllByUserIdInBulk(userId);
    userBookRepository.deleteAllByUserIdInBulk(userId);
  }

  @Override
  public UserBook getMyUserBook(Long userId, Long userBookId) {
    return userBookRepository.findByIdAndUserId(userBookId, userId)
        .orElseThrow(() -> new BusinessException(ShelfErrorCode.SHELF_BOOK_NOT_FOUND));
  }

  private List<UserBook> findShelf(Long userId, ReadingStatus status) {
    if (status == null) {
      return userBookRepository.findAllByUserIdOrderByUpdatedAtDesc(userId);
    }
    return userBookRepository.findAllByUserIdAndReadingStatusOrderByUpdatedAtDesc(userId, status);
  }

  // 다 읽은 책 연도 필터 (기능 82): 그해 1월 1일 ~ 12월 31일에 완독한 책
  private List<UserBook> findFinishedIn(Long userId, Year year) {
    return userBookRepository
        .findAllByUserIdAndReadingStatusAndFinishedAtBetweenOrderByFinishedAtDesc(userId,
            ReadingStatus.FINISHED, year.atDay(1), year.atMonth(12).atEndOfMonth());
  }

  // 총 쪽수를 바꾸면 진행률은 새 총 쪽수 기준으로 다시 계산된다 (progressRate가 매번 계산)
  private void changeTotalPage(UserBook userBook, Integer totalPage) {
    if (totalPage == null) {
      return;
    }
    validateTotalPage(totalPage);
    userBook.changeTotalPage(totalPage);
  }

  private void validateTotalPage(int totalPage) {
    if (totalPage < MIN_TOTAL_PAGE) {
      throw new BusinessException(ShelfErrorCode.SHELF_INVALID_TOTAL_PAGE);
    }
  }

  private void validateNotOnShelf(Long userId, Long bookId) {
    if (userBookRepository.existsByUserIdAndBookId(userId, bookId)) {
      throw new BusinessException(ShelfErrorCode.SHELF_BOOK_ALREADY_EXISTS);
    }
  }

  // 동시에 같은 책을 담는 요청이 와도 DB 유니크 제약으로 한 번만 저장된다
  private UserBook saveUnique(UserBook userBook) {
    try {
      return userBookRepository.saveAndFlush(userBook);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException(ShelfErrorCode.SHELF_BOOK_ALREADY_EXISTS);
    }
  }

  private LocalDate today() {
    return LocalDate.now(SEOUL);
  }

  @Override
  @Transactional
  public void addBookIfAbsent(Long userId, Long bookId, int totalPage) {
    validateTotalPage(totalPage);

    if (userBookRepository.existsByUserIdAndBookId(userId, bookId)) {
      return;
    }

    Book book = bookService.getBookById(bookId);

    UserBook userBook = UserBook.create(
            userId,
            book,
            ReadingStatus.READING,
            totalPage,
            today()
    );

    saveUnique(userBook);
  }

  @Override
  public Map<Long, Integer> getCurrentPages(
          List<Long> userIds, Long bookId) {

    return userBookRepository
            .findAllByUserIdInAndBookId(userIds, bookId)
            .stream()
            .collect(Collectors.toMap(
                    UserBook::getUserId,
                    UserBook::getCurrentPage
            ));
  }

  @Override
  public Map<Long, Map<Long, Integer>> getCurrentPagesByBooks(List<Long> userIds, List<Long> bookIds) {
    if (userIds.isEmpty() || bookIds.isEmpty()) {
      return Map.of();
    }

    return userBookRepository
            .findAllByUserIdInAndBookIdIn(userIds, bookIds)
            .stream()
            .collect(Collectors.groupingBy(
                    userBook -> userBook.getBook().getId(),
                    Collectors.toMap(
                            UserBook::getUserId,
                            UserBook::getCurrentPage
                    )
            ));
  }
}
