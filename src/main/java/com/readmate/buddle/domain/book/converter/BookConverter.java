package com.readmate.buddle.domain.book.converter;

import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse;
import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse.Document;
import com.readmate.buddle.domain.book.client.dto.KakaoBookSearchResponse.Meta;
import com.readmate.buddle.domain.book.client.dto.NlBookResponse;
import com.readmate.buddle.domain.book.dto.request.CreateBookRequest;
import com.readmate.buddle.domain.book.dto.response.CreateBookResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse.BookItem;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse.CustomBookItem;
import com.readmate.buddle.domain.book.dto.response.GetBookPageCountResponse;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// 외부 API 응답·요청 DTO ↔ 엔티티·응답 DTO 변환. 외부 응답 형식이 바뀌면 이 클래스만 고치면 된다.
public final class BookConverter {

  private static final int ISBN13_LENGTH = 13;
  private static final String AUTHOR_DELIMITER = ", ";
  private static final Pattern PAGE_NUMBER = Pattern.compile("\\d{1,5}");

  private BookConverter() {
  }

  public static GetBookListResponse toBookListResponse(KakaoBookSearchResponse response,
      List<Book> customBooks) {
    List<CustomBookItem> customBookItems = customBooks.stream()
        .map(BookConverter::toCustomBookItem)
        .toList();
    if (response == null || response.documents() == null) {
      return new GetBookListResponse(List.of(), customBookItems, true);
    }
    List<BookItem> books = response.documents().stream()
        .map(BookConverter::toBookItem)
        .toList();
    return new GetBookListResponse(books, customBookItems, isEnd(response.meta()));
  }

  public static GetBookPageCountResponse toPageCountResponse(String isbn,
      NlBookResponse response) {
    return new GetBookPageCountResponse(isbn, parsePage(firstPage(response)));
  }

  public static Book toSearchedBook(CreateBookRequest request) {
    return Book.createSearched(request.isbn(), request.title(), request.author(),
        request.publisher(), request.coverImageUrl());
  }

  public static Book toCustomBook(CreateBookRequest request, Long userId) {
    return Book.createCustom(request.title(), request.author(), userId);
  }

  public static CreateBookResponse toCreateBookResponse(Book book) {
    return new CreateBookResponse(book.getId(), book.isCustom());
  }

  // "8932473901 9788932473901" → 13자리를 고르고, 없으면 있는 것(10자리)을 쓴다
  static String extractIsbn(String rawIsbn) {
    if (rawIsbn == null) {
      return null;
    }
    List<String> isbns = Arrays.stream(rawIsbn.trim().split("\\s+"))
        .filter(isbn -> !isbn.isEmpty())
        .toList();
    return isbns.stream()
        .filter(isbn -> isbn.length() == ISBN13_LENGTH)
        .findFirst()
        .orElseGet(() -> isbns.stream().findFirst().orElse(null));
  }

  // "320 p." → 320, 숫자가 없으면 null
  static Integer parsePage(String rawPage) {
    if (rawPage == null) {
      return null;
    }
    Matcher matcher = PAGE_NUMBER.matcher(rawPage);
    if (!matcher.find()) {
      return null;
    }
    return Integer.valueOf(matcher.group());
  }

  private static CustomBookItem toCustomBookItem(Book book) {
    return new CustomBookItem(book.getId(), book.getTitle(), book.getAuthor());
  }

  private static BookItem toBookItem(Document document) {
    return new BookItem(
        extractIsbn(document.isbn()),
        document.title(),
        joinAuthors(document.authors()),
        document.publisher(),
        document.thumbnail());
  }

  private static String joinAuthors(List<String> authors) {
    if (authors == null) {
      return "";
    }
    return String.join(AUTHOR_DELIMITER, authors);
  }

  private static boolean isEnd(Meta meta) {
    if (meta == null) {
      return true;
    }
    return meta.isEnd();
  }

  private static String firstPage(NlBookResponse response) {
    if (response == null || response.docs() == null || response.docs().isEmpty()) {
      return null;
    }
    return response.docs().get(0).page();
  }
}
