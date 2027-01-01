package com.readmate.buddle.domain.user.service.impl;

import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_NOT_FOUND;

import com.readmate.buddle.domain.user.entity.GoalYear;
import com.readmate.buddle.domain.user.entity.ReadingGoal;
import com.readmate.buddle.domain.user.entity.ReadingGoalProgress;
import com.readmate.buddle.domain.user.entity.TargetBookCount;
import com.readmate.buddle.domain.user.entity.User;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.YearlyReadingGoal;
import com.readmate.buddle.domain.user.repository.ReadingGoalRepository;
import com.readmate.buddle.domain.user.repository.UserRepository;
import com.readmate.buddle.domain.user.service.FinishedBookCounter;
import com.readmate.buddle.domain.user.service.ReadingGoalService;
import com.readmate.buddle.domain.user.service.UserService;
import com.readmate.buddle.global.exception.BusinessException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReadingGoalServiceImpl implements ReadingGoalService {

  private final UserService userService;
  private final UserRepository userRepository;
  private final ReadingGoalRepository readingGoalRepository;
  private final FinishedBookCounter finishedBookCounter;

  @Override
  @Transactional(readOnly = true)
  public ReadingGoalProgress getProgress(UserId userId, GoalYear goalYear) {
    goalYear.validateReadable();
    userService.validateExists(userId);
    YearlyReadingGoal goal =
        findReadingGoal(userId, goalYear)
            .map(ReadingGoal::toYearlyReadingGoal)
            .orElseGet(() -> YearlyReadingGoal.notSet(goalYear.toYear()));
    return toProgress(userId, goal);
  }

  @Override
  @Transactional
  public ReadingGoalProgress setGoal(
      UserId userId, GoalYear goalYear, TargetBookCount targetBookCount) {
    goalYear.validateEditable();
    lockUser(userId);
    ReadingGoal readingGoal =
        findReadingGoal(userId, goalYear)
            .orElseGet(() -> create(userId, goalYear, targetBookCount));
    readingGoal.changeTarget(targetBookCount);
    return toProgress(userId, readingGoal.toYearlyReadingGoal());
  }

  private ReadingGoalProgress toProgress(UserId userId, YearlyReadingGoal goal) {
    int finishedBookCount = finishedBookCounter.count(userId, goal.year());
    return new ReadingGoalProgress(goal, finishedBookCount);
  }

  private Optional<ReadingGoal> findReadingGoal(UserId userId, GoalYear goalYear) {
    return readingGoalRepository.findByUserIdAndGoalYear(userId.value(), goalYear.value());
  }

  private ReadingGoal create(UserId userId, GoalYear goalYear, TargetBookCount targetBookCount) {
    ReadingGoal readingGoal = ReadingGoal.create(userId, goalYear, targetBookCount);
    return readingGoalRepository.save(readingGoal);
  }

  private void lockUser(UserId userId) {
    Optional<User> user = userRepository.findWithLockById(userId.value());
    user.orElseThrow(() -> new BusinessException(USER_NOT_FOUND));
  }
}
