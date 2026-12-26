package com.readmate.buddle.domain.book.repository;

import com.readmate.buddle.domain.book.entity.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

  Optional<Book> findFirstByIsbn(String isbn);

  // 책 검색 (기능 26): 내가 직접 등록한 책 중 제목·저자에 검색어가 들어간 책
  @Query("""
      select book from Book book
      where book.registeredUserId = :userId
        and book.isbn is null
        and (book.title like concat('%', :query, '%') or book.author like concat('%', :query, '%'))
      order by book.id desc
      """)
  List<Book> findMyCustomBooks(@Param("userId") Long userId, @Param("query") String query);

  // 회원 탈퇴: 직접 등록한 책은 남기고 등록자만 비운다
  @Modifying(flushAutomatically = true)
  @Query("update Book book set book.registeredUserId = null where book.registeredUserId = :userId")
  int clearRegisteredUser(@Param("userId") Long userId);
}
