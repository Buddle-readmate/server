package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.global.exception.CommonErrorCode.COMMON_INVALID_INPUT;

import com.readmate.buddle.global.exception.BusinessException;

public record Nickname(String value) {

  public static final int MIN_LENGTH = 2;
  public static final int MAX_LENGTH = 10;

  public Nickname {
    value = value.strip();
    validateLength(value);
  }

  private static void validateLength(String value) {
    if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
      throw new BusinessException(COMMON_INVALID_INPUT);
    }
  }
}
