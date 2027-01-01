package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.global.exception.CommonErrorCode.COMMON_INVALID_INPUT;

import com.readmate.buddle.global.exception.BusinessException;

public record NotificationSettingsUpdate(Boolean newStory, Boolean reply) {

  public NotificationSettingsUpdate {
    validateNotEmpty(newStory, reply);
  }

  public boolean newStoryOr(boolean currentNewStory) {
    if (newStory == null) {
      return currentNewStory;
    }
    return newStory;
  }

  public boolean replyOr(boolean currentReply) {
    if (reply == null) {
      return currentReply;
    }
    return reply;
  }

  private static void validateNotEmpty(Boolean newStory, Boolean reply) {
    if (newStory == null && reply == null) {
      throw new BusinessException(COMMON_INVALID_INPUT);
    }
  }
}
