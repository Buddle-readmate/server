package com.readmate.buddle.domain.user.converter;

import com.readmate.buddle.domain.user.dto.request.NotificationSettingsUpdateRequest;
import com.readmate.buddle.domain.user.dto.response.NotificationSettingsResponse;
import com.readmate.buddle.domain.user.dto.response.UserSettingsResponse;
import com.readmate.buddle.domain.user.dto.response.YearlyReadingGoalResponse;
import com.readmate.buddle.domain.user.entity.NotificationSettings;
import com.readmate.buddle.domain.user.entity.NotificationSettingsUpdate;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;
import com.readmate.buddle.domain.user.entity.YearlyReadingGoal;
import java.time.Year;

public final class UserSettingsConverter {

  private UserSettingsConverter() {}

  public static NotificationSettingsUpdate toNotificationUpdate(
      NotificationSettingsUpdateRequest request) {
    return new NotificationSettingsUpdate(request.newStory(), request.reply());
  }

  public static UserSettingsResponse toSettingsResponse(UserSettingsInfo settings) {
    return new UserSettingsResponse(
        toNotificationResponse(settings.notification()),
        toReadingGoalResponse(settings.readingGoal()));
  }

  public static NotificationSettingsResponse toNotificationResponse(
      NotificationSettings notification) {
    return new NotificationSettingsResponse(notification.newStory(), notification.reply());
  }

  private static YearlyReadingGoalResponse toReadingGoalResponse(YearlyReadingGoal readingGoal) {
    Year year = readingGoal.year();
    return new YearlyReadingGoalResponse(year.getValue(), readingGoal.targetBookCount());
  }
}
