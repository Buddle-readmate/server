package com.readmate.buddle.domain.shelf.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum ShelfErrorCode implements ErrorCode {
  SHELF_BOOK_NOT_FOUND(NOT_FOUND, "책장에서 책을 찾을 수 없어요."),
  SHELF_BOOK_ALREADY_EXISTS(CONFLICT, "이미 책장에 있는 책이에요."),
  SHELF_BOOK_IN_ROOM(CONFLICT, "참여 중인 교환독서 방이 있어요. 방을 나간 뒤 삭제할 수 있어요."),
  SHELF_INVALID_TOTAL_PAGE(BAD_REQUEST, "총 쪽수는 1 이상이어야 해요.");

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
