package com.readmate.buddle.domain.book.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "books")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // 직접 등록한 책은 ISBN이 없다.
  @Column(name = "isbn", length = 30)
  private String isbn;

  @Column(name = "title", nullable = false)
  private String title;

  @Column(name = "author", nullable = false)
  private String author;

  @Column(name = "publisher", length = 100)
  private String publisher;

  // API가 주는 표지 URL. 이미지는 저장하지 않는다.
  @Column(name = "cover_image_url", length = 500)
  private String coverImageUrl;

  // 직접 등록한 사용자. 등록자가 탈퇴하면 null이 된다 (책은 다른 사람의 방에서 쓰일 수 있어 남긴다)
  @Column(name = "registered_user_id")
  private Long registeredUserId;

  public static Book createSearched(String isbn, String title, String author,
      String publisher, String coverImageUrl) {
    Book book = new Book();
    book.isbn = isbn;
    book.title = title;
    book.author = author;
    book.publisher = publisher;
    book.coverImageUrl = coverImageUrl;
    return book;
  }

  public static Book createCustom(String title, String author, Long registeredUserId) {
    Book book = new Book();
    book.title = title;
    book.author = author;
    book.registeredUserId = registeredUserId;
    return book;
  }

  // 검색한 책은 항상 ISBN이 있고, 직접 등록한 책은 ISBN이 없다
  public boolean isCustom() {
    return isbn == null;
  }

  // 도서 정보 수정 (기능 84): 직접 등록한 책의 제목·저자. 바꿀 값만 받고 null은 그대로 둔다
  public void changeInfo(String title, String author) {
    if (title != null) {
      this.title = title;
    }
    if (author != null) {
      this.author = author;
    }
  }

  // 직접 등록한 책은 등록한 사람만 제목·저자를 수정할 수 있다 (기능 84)
  public boolean isEditableBy(Long userId) {
    if (!isCustom()) {
      return false;
    }
    return userId.equals(registeredUserId);
  }

  // 직접 등록한 책은 등록한 사람만 선택할 수 있다 (요구사항 명세서)
  public boolean isSelectableBy(Long userId) {
    if (!isCustom()) {
      return true;
    }
    return userId.equals(registeredUserId);
  }
}
