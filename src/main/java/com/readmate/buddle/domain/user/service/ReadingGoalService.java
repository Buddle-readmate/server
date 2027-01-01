package com.readmate.buddle.domain.user.service;

import com.readmate.buddle.domain.user.entity.GoalYear;
import com.readmate.buddle.domain.user.entity.ReadingGoalProgress;
import com.readmate.buddle.domain.user.entity.TargetBookCount;
import com.readmate.buddle.domain.user.entity.UserId;

public interface ReadingGoalService {

  ReadingGoalProgress getProgress(UserId userId, GoalYear goalYear);

  ReadingGoalProgress setGoal(UserId userId, GoalYear goalYear, TargetBookCount targetBookCount);
}
