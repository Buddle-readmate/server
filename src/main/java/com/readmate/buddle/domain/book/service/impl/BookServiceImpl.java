package com.readmate.buddle.domain.book.service.impl;

import com.readmate.buddle.domain.book.client.KakaoBookClient;
import com.readmate.buddle.domain.book.client.NlBookClient;
import com.readmate.buddle.domain.book.converter.BookConverter;
import com.readmate.buddle.domain.book.dto.request.CreateBookRequest;
import com.readmate.buddle.domain.book.dto.response.CreateBookResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookPageCountResponse;
import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.book.exception.BookErrorCode;
import com.readmate.buddle.domain.book.repository.BookRepository;
import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.global.exception.BusinessException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

  private static final int FIRST_PAGE = 1;
  private static final Pattern ISBN_FORMAT = Pattern.compile("\\d{13}|\\d{9}[\\dXx]");

  private final KakaoBookClient kakaoBookClient;
  private final NlBookClient nlBookClient;
  private final BookRepository bookRepository;

  // 직접 등록한 책은 등록한 사람에게만 검색된다 (기능 26)
  @Override
  public GetBookListResponse getBookList(Long userId, String query, int page, int size) {
    validateQuery(query);
    String trimmedQuery = query.trim();
    return BookConverter.toBookListResponse(kakaoBookClient.search(trimmedQuery, page, size),
        findMyCustomBooks(userId, trimmedQuery, page));
  }

  @Override
  public GetBookPageCountResponse getBookPageCount(String isbn) {
    validateIsbn(isbn);
    return BookConverter.toPageCountResponse(isbn, nlBookClient.findByIsbn(isbn));
  }

  @Override
  @Transactional
  public CreateBookResponse createBook(Long userId, CreateBookRequest request) {
    if (request.isCustom()) {
      Book customBook = bookRepository.save(BookConverter.toCustomBook(request, userId));
      return BookConverter.toCreateBookResponse(customBook);
    }
    validateIsbn(request.isbn());
    Book book = bookRepository.findFirstByIsbn(request.isbn())
        .orElseGet(() -> bookRepository.save(BookConverter.toSearchedBook(request)));
    return BookConverter.toCreateBookResponse(book);
  }

  @Override
  public Book getSelectableBook(Long userId, Long bookId) {
    return bookRepository.findById(bookId)
        .filter(book -> book.isSelectableBy(userId))
        .orElseThrow(() -> new BusinessException(BookErrorCode.BOOK_NOT_FOUND));
  }

  @Override
  @Transactional
  public void updateCustomBook(Long userId, Book book, String title, String author) {
    if (title == null && author == null) {
      return;
    }
    if (!book.isEditableBy(userId)) {
      throw new BusinessException(BookErrorCode.BOOK_NOT_EDITABLE);
    }
    book.changeInfo(title, author);
  }

  @Override
  @Transactional
  public void clearRegisteredUser(Long userId) {
    bookRepository.clearRegisteredUser(userId);
  }

  private List<Book> findMyCustomBooks(Long userId, String query, int page) {
    if (page != FIRST_PAGE) {
      return List.of();
    }
    return bookRepository.findMyCustomBooks(userId, query);
  }

  private void validateQuery(String query) {
    if (query == null || query.isBlank()) {
      throw new BusinessException(BookErrorCode.BOOK_INVALID_SEARCH_QUERY);
    }
  }

  private void validateIsbn(String isbn) {
    if (isbn == null || !ISBN_FORMAT.matcher(isbn).matches()) {
      throw new BusinessException(BookErrorCode.BOOK_INVALID_ISBN);
    }
  }

  @Override
  public Book getBookById(Long bookId) {
    return bookRepository.findById(bookId)
            .orElseThrow(() ->
                    new BusinessException(BookErrorCode.BOOK_NOT_FOUND));
  }

  @Override
  public Map<Long, Book> getBooksByIds(List<Long> bookIds) {
    return bookRepository.findAllById(bookIds)
            .stream()
            .collect(Collectors.toMap(
                    Book::getId,
                    Function.identity()
            ));
  }
}
