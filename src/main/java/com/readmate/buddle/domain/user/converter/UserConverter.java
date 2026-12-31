package com.readmate.buddle.domain.user.converter;

import com.readmate.buddle.domain.user.dto.response.UserProfileResponse;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;

public final class UserConverter {

  private UserConverter() {}

  public static UserProfileResponse toProfileResponse(UserProfile profile) {
    UserId userId = profile.userId();
    return new UserProfileResponse(
        userId.value(), profile.nickname(), profile.profileImage(), profile.onboarded());
  }
}
