package com.readmate.buddle.domain.readinglog.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum ReadingLogErrorCode implements ErrorCode {
  READING_LOG_INVALID_PAGE(BAD_REQUEST, "쪽수는 1 이상 총 쪽수 이하이고, 시작 쪽이 끝 쪽보다 클 수 없어요."),
  READING_LOG_FUTURE_DATE(BAD_REQUEST, "오늘 이후 날짜에는 기록할 수 없어요."),
  READING_LOG_NOT_READING(BAD_REQUEST, "읽는 중인 책만 기록할 수 있어요."),
  READING_LOG_NOT_FOUND(NOT_FOUND, "독서기록을 찾을 수 없어요."),
  READING_LOG_CONFLICT(CONFLICT, "같은 날 기록이 동시에 저장되고 있어요. 다시 시도해 주세요."),
  CALENDAR_INVALID_DATE(BAD_REQUEST, "날짜 형식이 올바르지 않아요. (yyyy-MM 또는 yyyy-MM-dd)");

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
