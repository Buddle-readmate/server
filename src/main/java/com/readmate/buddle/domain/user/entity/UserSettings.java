package com.readmate.buddle.domain.user.entity;

import static lombok.AccessLevel.PROTECTED;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicUpdate
@Table(name = "user_settings")
@NoArgsConstructor(access = PROTECTED)
public class UserSettings extends BaseEntity {

  @Id
  @Column(name = "user_id")
  private Long userId;

  @Column(name = "notify_new_story", nullable = false)
  private boolean notifyNewStory;

  @Column(name = "notify_reply", nullable = false)
  private boolean notifyReply;

  private UserSettings(Long userId) {
    this.userId = userId;
    this.notifyNewStory = true;
    this.notifyReply = true;
  }

  public static UserSettings createDefault(UserId userId) {
    return new UserSettings(userId.value());
  }

  public void updateNotification(NotificationSettingsUpdate update) {
    this.notifyNewStory = update.newStoryOr(notifyNewStory);
    this.notifyReply = update.replyOr(notifyReply);
  }

  public NotificationSettings toNotificationSettings() {
    return new NotificationSettings(notifyNewStory, notifyReply);
  }
}
