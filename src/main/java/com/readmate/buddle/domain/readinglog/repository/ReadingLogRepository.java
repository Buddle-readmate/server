package com.readmate.buddle.domain.readinglog.repository;

import com.readmate.buddle.domain.readinglog.entity.ReadingLog;
import com.readmate.buddle.domain.shelf.entity.UserBook;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReadingLogRepository extends JpaRepository<ReadingLog, Long> {

  Optional<ReadingLog> findByUserBookAndReadDate(UserBook userBook, LocalDate readDate);

  // 진도는 가장 최근 날짜의 기록 기준이다
  Optional<ReadingLog> findFirstByUserBookOrderByReadDateDesc(UserBook userBook);

  // 책 상세 "내 독서 기록" 탭 (기능 85): 최근 날짜부터
  List<ReadingLog> findAllByUserBookOrderByReadDateDesc(UserBook userBook);

  // 남의 기록은 찾지 못하게 userId까지 같이 조건으로 건다
  @EntityGraph(attributePaths = {"userBook", "userBook.book"})
  Optional<ReadingLog> findByIdAndUserBookUserId(Long id, Long userId);

  void deleteAllByUserBook(UserBook userBook);

  // 회원 탈퇴: 그 회원 책장의 독서기록을 한 번에 지운다
  @Modifying(flushAutomatically = true)
  @Query("""
      delete from ReadingLog readingLog
      where readingLog.userBook.id in (
        select userBook.id from UserBook userBook where userBook.userId = :userId)
      """)
  int deleteAllByUserIdInBulk(@Param("userId") Long userId);

  // 캘린더: 기록·책장·책을 한 번에 가져와서 N+1을 막는다
  @Query("""
      select readingLog from ReadingLog readingLog
      join fetch readingLog.userBook userBook
      join fetch userBook.book
      where userBook.userId = :userId
        and readingLog.readDate between :startDate and :endDate
      order by readingLog.readDate, readingLog.id
      """)
  List<ReadingLog> findCalendarLogs(@Param("userId") Long userId,
      @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
