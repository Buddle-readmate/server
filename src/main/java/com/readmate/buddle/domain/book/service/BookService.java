package com.readmate.buddle.domain.book.service;

import com.readmate.buddle.domain.book.dto.request.CreateBookRequest;
import com.readmate.buddle.domain.book.dto.response.CreateBookResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookPageCountResponse;
import com.readmate.buddle.domain.book.entity.Book;

import java.util.List;
import java.util.Map;

public interface BookService {

  // 카카오 책 검색 API로 책을 검색한다. 첫 페이지에는 내가 직접 등록한 책도 함께 준다 (기능 7, 26)
  GetBookListResponse getBookList(Long userId, String query, int page, int size);

  // 국립중앙도서관 API로 ISBN의 총 쪽수를 조회한다
  GetBookPageCountResponse getBookPageCount(String isbn);

  // 고른 책을 DB에 등록한다. 같은 ISBN이 있으면 기존 책을 돌려준다
  CreateBookResponse createBook(Long userId, CreateBookRequest request);

  // 다른 도메인(책장, 방)이 쓸 책 조회. 직접 등록한 남의 책은 찾을 수 없다
  Book getSelectableBook(Long userId, Long bookId);

  // 도서 정보 수정 (기능 84): 직접 등록한 본인의 책만 제목·저자를 바꾼다
  void updateCustomBook(Long userId, Book book, String title, String author);

  // 회원 탈퇴: 그 회원이 직접 등록한 책은 남기고 등록자만 비운다
  void clearRegisteredUser(Long userId);

  // 책 ID를 기준으로 책 조회
  Book getBookById(Long bookId);

  // 여러 도서 ID에 해당하는 도서 정보를 일괄 조회 (방 목록 조회용)
  Map<Long, Book> getBooksByIds(List<Long> bookIds);
}
