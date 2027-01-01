package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.global.exception.CommonErrorCode.COMMON_INVALID_INPUT;

import com.readmate.buddle.global.exception.BusinessException;

public record TargetBookCount(int value) {

  public static final int MIN = 1;
  public static final int MAX = 365;

  public TargetBookCount {
    validateRange(value);
  }

  private static void validateRange(int value) {
    if (value < MIN || value > MAX) {
      throw new BusinessException(COMMON_INVALID_INPUT);
    }
  }
}
