package com.readmate.buddle.domain.user.converter;

import com.readmate.buddle.domain.user.dto.response.NotificationSettingsResponse;
import com.readmate.buddle.domain.user.dto.response.UserSettingsResponse;
import com.readmate.buddle.domain.user.dto.response.YearlyReadingGoalResponse;
import com.readmate.buddle.domain.user.entity.NotificationSettings;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;
import com.readmate.buddle.domain.user.entity.YearlyReadingGoal;
import java.time.Year;

public final class UserSettingsConverter {

  private UserSettingsConverter() {}

  public static UserSettingsResponse toSettingsResponse(UserSettingsInfo settings) {
    return new UserSettingsResponse(
        toNotificationResponse(settings.notification()),
        toReadingGoalResponse(settings.readingGoal()));
  }

  private static NotificationSettingsResponse toNotificationResponse(
      NotificationSettings notification) {
    return new NotificationSettingsResponse(notification.newStory(), notification.reply());
  }

  private static YearlyReadingGoalResponse toReadingGoalResponse(YearlyReadingGoal readingGoal) {
    Year year = readingGoal.year();
    return new YearlyReadingGoalResponse(year.getValue(), readingGoal.targetBookCount());
  }
}
