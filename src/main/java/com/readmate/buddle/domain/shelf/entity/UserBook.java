package com.readmate.buddle.domain.shelf.entity;

import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
    name = "user_books",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_user_books_user_book",
        columnNames = {"user_id", "book_id"}
    )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserBook extends BaseEntity {

  private static final int START_PAGE = 0;
  private static final int MIN_PAGE = 1;
  private static final int FULL_PERCENT = 100;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // TODO: User 엔티티가 생기면 @ManyToOne User 로 교체
  @Column(name = "user_id", nullable = false)
  private Long userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "book_id", nullable = false)
  private Book book;

  @Enumerated(EnumType.STRING)
  @Column(name = "reading_status", nullable = false)
  private ReadingStatus readingStatus;

  // 내 총 쪽수
  @Column(name = "total_page", nullable = false)
  private int totalPage;

  @Column(name = "current_page", nullable = false)
  private int currentPage;

  // 읽기 시작한 날짜. 명세·ERD에는 없고 사용자 결정으로 추가 (2026-11-30)
  @Column(name = "started_at")
  private LocalDate startedAt;

  @Column(name = "finished_at")
  private LocalDate finishedAt;

  private UserBook(Long userId, Book book, int totalPage) {
    validateTotalPage(totalPage);
    this.userId = userId;
    this.book = book;
    this.totalPage = totalPage;
    this.currentPage = START_PAGE;
  }

  public static UserBook create(Long userId, Book book, ReadingStatus readingStatus,
      int totalPage, LocalDate createdDate) {
    UserBook userBook = new UserBook(userId, book, totalPage);
    userBook.changeStatus(readingStatus, createdDate);
    return userBook;
  }

  // 오늘 기록하기: 현재 진도보다 작은 쪽도 반영한다 (확인은 화면에서 받는다)
  public void recordPage(int page, LocalDate readDate) {
    validatePage(page);
    startReadingOn(readDate);
    int previousPage = currentPage;
    this.currentPage = page;
    if (currentPage >= totalPage) {
      finish(readDate);
      return;
    }
    reopenIfLowered(previousPage);
  }

  // 방 안 기록: 현재 진도보다 클 때만 진도를 올린다
  public void recordRoomPage(int page, LocalDate readDate) {
    if (page <= currentPage) {
      return;
    }
    recordPage(page, readDate);
  }

  public void changeStatus(ReadingStatus readingStatus, LocalDate changedDate) {
    if (readingStatus == ReadingStatus.FINISHED) {
      finish(changedDate);
      return;
    }
    this.readingStatus = readingStatus;
    this.finishedAt = null;
    applyStartedAt(readingStatus, changedDate);
  }

  public void changeTotalPage(int totalPage) {
    validateTotalPage(totalPage);
    this.totalPage = totalPage;
  }

  // 독서기록이 모두 지워지면 진도를 처음으로 돌린다
  public void clearProgress() {
    this.currentPage = START_PAGE;
    reopenIfFinished();
  }

  // 진행률(%) = 현재 쪽 ÷ 내 총 쪽수. 방 기록으로 총 쪽수를 넘을 수 있어 100에서 자른다
  public int progressRate() {
    return Math.min(currentPage * FULL_PERCENT / totalPage, FULL_PERCENT);
  }

  // 읽는 중이 되면 시작일을 남기고, 읽고 싶은 책으로 돌리면 시작일을 지운다
  private void applyStartedAt(ReadingStatus readingStatus, LocalDate changedDate) {
    if (readingStatus == ReadingStatus.WANT_TO_READ) {
      this.startedAt = null;
      return;
    }
    startReadingOn(changedDate);
  }

  // 시작일은 더 이른 날짜를 남긴다 (지난 날짜 기록을 추가하면 앞당겨진다)
  public void startReadingOn(LocalDate date) {
    if (startedAt != null && !date.isBefore(startedAt)) {
      return;
    }
    this.startedAt = date;
  }

  private void finish(LocalDate finishedDate) {
    this.readingStatus = ReadingStatus.FINISHED;
    this.finishedAt = finishedDate;
  }

  // 진도가 줄었을 때만 다시 읽는 중으로 돌린다 (수동으로 다 읽음 처리한 책을 지킨다)
  private void reopenIfLowered(int previousPage) {
    if (currentPage >= previousPage) {
      return;
    }
    reopenIfFinished();
  }

  // 다 읽은 책의 진도를 줄이면 다시 읽는 중으로 돌아간다
  private void reopenIfFinished() {
    if (readingStatus != ReadingStatus.FINISHED) {
      return;
    }
    this.readingStatus = ReadingStatus.READING;
    this.finishedAt = null;
  }

  private static void validatePage(int page) {
    if (page < MIN_PAGE) {
      throw new IllegalArgumentException("쪽수는 1 이상이어야 합니다.");
    }
  }

  private static void validateTotalPage(int totalPage) {
    if (totalPage < MIN_PAGE) {
      throw new IllegalArgumentException("총 쪽수는 1 이상이어야 합니다.");
    }
  }
}
