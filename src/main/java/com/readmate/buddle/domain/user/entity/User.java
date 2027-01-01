package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_ALREADY_ONBOARDED;
import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_ONBOARDING_REQUIRED;
import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

import com.readmate.buddle.global.common.BaseEntity;
import com.readmate.buddle.global.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
    name = "users",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_users_provider_provider_id",
            columnNames = {"provider", "provider_id"}))
@NoArgsConstructor(access = PROTECTED)
public class User extends BaseEntity {

  @Id
  @GeneratedValue(strategy = IDENTITY)
  private Long id;

  @Enumerated(STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "provider", nullable = false, length = 20)
  private SocialProvider provider;

  @Column(name = "provider_id", nullable = false)
  private String providerId;

  @Getter
  @Column(name = "nickname", length = Nickname.MAX_LENGTH)
  private String nickname;

  @Getter
  @Enumerated(STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "profile_image", length = 20)
  private ProfileImage profileImage;

  private User(SocialProvider provider, String providerId) {
    this.provider = provider;
    this.providerId = providerId;
  }

  public static User register(SocialProvider provider, String providerId) {
    return new User(provider, providerId);
  }

  public void completeOnboarding(Nickname nickname, ProfileImage profileImage) {
    validateNotOnboarded();
    this.nickname = nickname.value();
    this.profileImage = profileImage;
  }

  public void updateProfile(ProfileUpdate profileUpdate) {
    validateOnboarded();
    this.nickname = profileUpdate.nicknameOr(nickname);
    this.profileImage = profileUpdate.profileImageOr(profileImage);
  }

  public UserId toUserId() {
    return new UserId(id);
  }

  public boolean isOnboarded() {
    return nickname != null;
  }

  public UserLoginInfo toLoginInfo() {
    return new UserLoginInfo(toUserId(), isOnboarded());
  }

  public UserProfile toProfile() {
    return new UserProfile(toUserId(), nickname, profileImage, isOnboarded());
  }

  private void validateNotOnboarded() {
    if (isOnboarded()) {
      throw new BusinessException(USER_ALREADY_ONBOARDED);
    }
  }

  private void validateOnboarded() {
    if (isOnboarded()) {
      return;
    }
    throw new BusinessException(USER_ONBOARDING_REQUIRED);
  }
}
