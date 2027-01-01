package com.readmate.buddle.domain.user.service;

import com.readmate.buddle.domain.user.entity.NotificationSettings;
import com.readmate.buddle.domain.user.entity.NotificationSettingsUpdate;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;

public interface UserSettingsService {

  UserSettingsInfo getSettings(UserId userId);

  NotificationSettings updateNotification(UserId userId, NotificationSettingsUpdate update);
}
