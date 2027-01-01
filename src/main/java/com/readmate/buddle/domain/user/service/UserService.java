package com.readmate.buddle.domain.user.service;

import com.readmate.buddle.domain.user.entity.ProfileUpdate;
import com.readmate.buddle.domain.user.entity.SocialProvider;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserLoginInfo;
import com.readmate.buddle.domain.user.entity.UserProfile;

public interface UserService {

  UserLoginInfo findOrRegister(SocialProvider provider, String providerId);

  UserProfile getProfile(UserId userId);

  UserProfile updateProfile(UserId userId, ProfileUpdate profileUpdate);

  void withdraw(UserId userId);

  boolean exists(UserId userId);

  void validateExists(UserId userId);
}
