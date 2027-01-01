package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_READING_GOAL_YEAR_NOT_ALLOWED;
import static com.readmate.buddle.global.exception.CommonErrorCode.COMMON_INVALID_INPUT;

import com.readmate.buddle.global.exception.BusinessException;
import java.time.Year;
import java.time.ZoneId;

public record GoalYear(int value) {

  private static final int MIN_YEAR = 2000;
  private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

  public static GoalYear current() {
    Year currentYear = Year.now(SEOUL);
    return new GoalYear(currentYear.getValue());
  }

  public void validateReadable() {
    GoalYear current = current();
    if (value < MIN_YEAR || value > current.value()) {
      throw new BusinessException(COMMON_INVALID_INPUT);
    }
  }

  public void validateEditable() {
    if (equals(current())) {
      return;
    }
    throw new BusinessException(USER_READING_GOAL_YEAR_NOT_ALLOWED);
  }

  public Year toYear() {
    return Year.of(value);
  }
}
