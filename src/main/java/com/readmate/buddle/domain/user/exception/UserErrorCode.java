package com.readmate.buddle.domain.user.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
  USER_NOT_FOUND(NOT_FOUND, "존재하지 않는 회원입니다."),
  USER_REQUIRED_TERMS_NOT_AGREED(BAD_REQUEST, "필수 약관에 모두 동의해야 가입할 수 있습니다."),
  USER_ALREADY_ONBOARDED(CONFLICT, "이미 가입을 완료한 회원입니다."),
  USER_ONBOARDING_REQUIRED(FORBIDDEN, "가입을 먼저 완료해 주세요."),
  USER_READING_GOAL_YEAR_NOT_ALLOWED(BAD_REQUEST, "독서 목표는 올해만 설정할 수 있습니다.");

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
