package com.readmate.buddle.domain.user.entity;

import java.time.Year;

public record YearlyReadingGoal(Year year, Integer targetBookCount) {

  public static YearlyReadingGoal notSet(Year year) {
    return new YearlyReadingGoal(year, null);
  }
}
