package com.readmate.buddle.domain.user.service.impl;

import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_ONBOARDING_REQUIRED;

import com.readmate.buddle.domain.user.entity.NotificationSettings;
import com.readmate.buddle.domain.user.entity.NotificationSettingsUpdate;
import com.readmate.buddle.domain.user.entity.ReadingGoal;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserSettings;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;
import com.readmate.buddle.domain.user.entity.YearlyReadingGoal;
import com.readmate.buddle.domain.user.repository.ReadingGoalRepository;
import com.readmate.buddle.domain.user.repository.UserSettingsRepository;
import com.readmate.buddle.domain.user.service.UserService;
import com.readmate.buddle.domain.user.service.UserSettingsService;
import com.readmate.buddle.global.exception.BusinessException;
import java.time.Year;
import java.time.ZoneId;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserSettingsServiceImpl implements UserSettingsService {

  private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

  private final UserService userService;
  private final UserSettingsRepository userSettingsRepository;
  private final ReadingGoalRepository readingGoalRepository;

  @Override
  @Transactional(readOnly = true)
  public UserSettingsInfo getSettings(UserId userId) {
    UserSettings userSettings = findUserSettings(userId);
    YearlyReadingGoal readingGoal = findReadingGoal(userId, Year.now(SEOUL));
    return new UserSettingsInfo(userSettings.toNotificationSettings(), readingGoal);
  }

  @Override
  @Transactional
  public NotificationSettings updateNotification(UserId userId, NotificationSettingsUpdate update) {
    UserSettings userSettings = findUserSettings(userId);
    userSettings.updateNotification(update);
    return userSettings.toNotificationSettings();
  }

  private UserSettings findUserSettings(UserId userId) {
    userService.validateExists(userId);
    Optional<UserSettings> userSettings = userSettingsRepository.findById(userId.value());
    return userSettings.orElseThrow(() -> new BusinessException(USER_ONBOARDING_REQUIRED));
  }

  private YearlyReadingGoal findReadingGoal(UserId userId, Year year) {
    Optional<ReadingGoal> readingGoal =
        readingGoalRepository.findByUserIdAndGoalYear(userId.value(), year.getValue());
    return readingGoal
        .map(ReadingGoal::toYearlyReadingGoal)
        .orElseGet(() -> YearlyReadingGoal.notSet(year));
  }
}
