package com.readmate.buddle.domain.shelf.repository;

import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.entity.UserBook;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {

  boolean existsByUserIdAndBookId(Long userId, Long bookId);

  // book을 함께 조회해서 목록에서 책 정보를 꺼낼 때 N+1이 생기지 않게 한다
  @EntityGraph(attributePaths = "book")
  List<UserBook> findAllByUserIdOrderByUpdatedAtDesc(Long userId);

  @EntityGraph(attributePaths = "book")
  List<UserBook> findAllByUserIdAndReadingStatusOrderByUpdatedAtDesc(Long userId,
      ReadingStatus readingStatus);

  // 다 읽은 책 연도 필터 (기능 82): 그 기간에 완독한 책
  @EntityGraph(attributePaths = "book")
  List<UserBook> findAllByUserIdAndReadingStatusAndFinishedAtBetweenOrderByFinishedAtDesc(
      Long userId, ReadingStatus readingStatus, LocalDate startDate, LocalDate endDate);

  // 월 독서 리포트 (기능 86): 그 기간에 완독한 책 권수
  long countByUserIdAndReadingStatusAndFinishedAtBetween(Long userId,
      ReadingStatus readingStatus, LocalDate startDate, LocalDate endDate);

  // 남의 책장 책은 찾지 못하게 userId까지 같이 조건으로 건다
  @EntityGraph(attributePaths = "book")
  Optional<UserBook> findByIdAndUserId(Long id, Long userId);

  Optional<UserBook> findByUserIdAndBookId(Long userId, Long bookId);

  // 회원 탈퇴: 그 회원의 책장을 한 번에 지운다 (독서기록을 먼저 지워야 한다)
  @Modifying(flushAutomatically = true)
  @Query("delete from UserBook userBook where userBook.userId = :userId")
  int deleteAllByUserIdInBulk(@Param("userId") Long userId);

  // 교환독서방 멤버들의 독서 진도 일괄 조회
  List<UserBook> findAllByUserIdInAndBookId(List<Long> userIds, Long bookId);

  // 여러 사용자와 도서에 해당하는 책장 정보 일괄 조회
  List<UserBook> findAllByUserIdInAndBookIdIn(
          List<Long> userIds,
          List<Long> bookIds
  );
}
