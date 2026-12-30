package com.readmate.buddle.domain.readinglog.entity;

import com.readmate.buddle.domain.shelf.entity.UserBook;
import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

// 날짜별로 그날 읽은 범위(시작 쪽 ~ 끝 쪽)를 남긴다. 하루에 책당 1개(같은 날 다시 기록하면 덮어쓴다).
@Getter
@Entity
@Table(
    name = "reading_logs",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_reading_logs_user_book_read_date",
        columnNames = {"user_book_id", "read_date"}
    )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReadingLog extends BaseEntity {

  private static final int MIN_PAGE = 1;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // 사용자 + 책 = 책장의 책(UserBook)
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_book_id", nullable = false)
  private UserBook userBook;

  @Column(name = "read_date", nullable = false)
  private LocalDate readDate;

  @Column(name = "start_page", nullable = false)
  private int startPage;

  @Column(name = "end_page", nullable = false)
  private int endPage;

  private ReadingLog(UserBook userBook, LocalDate readDate) {
    this.userBook = userBook;
    this.readDate = readDate;
  }

  public static ReadingLog create(UserBook userBook, LocalDate readDate, int startPage,
      int endPage) {
    ReadingLog readingLog = new ReadingLog(userBook, readDate);
    readingLog.overwrite(startPage, endPage);
    return readingLog;
  }

  // 오늘 기록하기·지난 날짜 기록·수정: 그날 범위를 새 값으로 바꾼다
  public void overwrite(int startPage, int endPage) {
    validateRange(startPage, endPage);
    this.startPage = startPage;
    this.endPage = endPage;
  }

  // 방 안 기록으로 진도가 오르면 그날 범위의 끝을 늘린다 (시작 쪽은 그대로)
  public void extendTo(int endPage) {
    overwrite(Math.min(startPage, endPage), Math.max(this.endPage, endPage));
  }

  // 그날 읽은 쪽수 (잔디·월 리포트용)
  public int readPageCount() {
    return endPage - startPage + 1;
  }

  private static void validateRange(int startPage, int endPage) {
    if (startPage < MIN_PAGE || startPage > endPage) {
      throw new IllegalArgumentException("쪽 범위는 1 이상이고 시작 쪽이 끝 쪽보다 클 수 없습니다.");
    }
  }
}
