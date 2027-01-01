package com.readmate.buddle.domain.user.entity;

public record ReadingGoalProgress(YearlyReadingGoal goal, int finishedBookCount) {

  private static final int PERCENT = 100;

  public Integer progressRate() {
    Integer targetBookCount = goal.targetBookCount();
    if (targetBookCount == null) {
      return null;
    }
    return finishedBookCount * PERCENT / targetBookCount;
  }
}
