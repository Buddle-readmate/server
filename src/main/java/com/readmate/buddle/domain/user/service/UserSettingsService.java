package com.readmate.buddle.domain.user.service;

import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;

public interface UserSettingsService {

  UserSettingsInfo getSettings(UserId userId);
}
