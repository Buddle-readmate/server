package com.readmate.buddle.domain.user.converter;

import com.readmate.buddle.domain.user.dto.request.ReadingGoalRequest;
import com.readmate.buddle.domain.user.dto.response.ReadingGoalProgressResponse;
import com.readmate.buddle.domain.user.entity.ReadingGoalProgress;
import com.readmate.buddle.domain.user.entity.TargetBookCount;
import com.readmate.buddle.domain.user.entity.YearlyReadingGoal;
import java.time.Year;

public final class ReadingGoalConverter {

  private ReadingGoalConverter() {}

  public static TargetBookCount toTargetBookCount(ReadingGoalRequest request) {
    return new TargetBookCount(request.targetBookCount());
  }

  public static ReadingGoalProgressResponse toProgressResponse(ReadingGoalProgress progress) {
    YearlyReadingGoal goal = progress.goal();
    Year year = goal.year();
    return new ReadingGoalProgressResponse(
        year.getValue(),
        goal.targetBookCount(),
        progress.finishedBookCount(),
        progress.progressRate());
  }
}
