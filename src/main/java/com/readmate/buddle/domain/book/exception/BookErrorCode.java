package com.readmate.buddle.domain.book.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum BookErrorCode implements ErrorCode {
  BOOK_INVALID_SEARCH_QUERY(BAD_REQUEST, "검색어를 입력해 주세요."),
  BOOK_INVALID_ISBN(BAD_REQUEST, "ISBN은 10자리 또는 13자리여야 해요."),
  BOOK_NOT_FOUND(NOT_FOUND, "책을 찾을 수 없어요."),
  BOOK_NOT_EDITABLE(FORBIDDEN, "직접 등록한 본인의 책만 제목·저자를 수정할 수 있어요."),
  BOOK_EXTERNAL_API_UNAVAILABLE(
      SERVICE_UNAVAILABLE, "책 정보를 잠시 불러올 수 없어요. 잠시 후 다시 시도해 주세요.");

  private final HttpStatus status;
  private final String message;

  @Override
  public HttpStatus status() {
    return status;
  }

  @Override
  public String message() {
    return message;
  }
}
