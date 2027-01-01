package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.global.exception.CommonErrorCode.COMMON_INVALID_INPUT;

import com.readmate.buddle.global.exception.BusinessException;

public record ProfileUpdate(Nickname nickname, ProfileImage profileImage) {

  public ProfileUpdate {
    validateNotEmpty(nickname, profileImage);
  }

  public String nicknameOr(String currentNickname) {
    if (nickname == null) {
      return currentNickname;
    }
    return nickname.value();
  }

  public ProfileImage profileImageOr(ProfileImage currentProfileImage) {
    if (profileImage == null) {
      return currentProfileImage;
    }
    return profileImage;
  }

  private static void validateNotEmpty(Nickname nickname, ProfileImage profileImage) {
    if (nickname == null && profileImage == null) {
      throw new BusinessException(COMMON_INVALID_INPUT);
    }
  }
}
