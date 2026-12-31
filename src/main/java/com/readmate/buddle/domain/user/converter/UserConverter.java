package com.readmate.buddle.domain.user.converter;

import static com.readmate.buddle.domain.user.entity.TermType.AGE_OVER_14;
import static com.readmate.buddle.domain.user.entity.TermType.PRIVACY;
import static com.readmate.buddle.domain.user.entity.TermType.SERVICE;

import com.readmate.buddle.domain.user.dto.request.OnboardingRequest;
import com.readmate.buddle.domain.user.dto.request.TermAgreementsRequest;
import com.readmate.buddle.domain.user.dto.response.UserProfileResponse;
import com.readmate.buddle.domain.user.entity.Nickname;
import com.readmate.buddle.domain.user.entity.Onboarding;
import com.readmate.buddle.domain.user.entity.TermAgreements;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;
import java.util.Map;

public final class UserConverter {

  private UserConverter() {}

  public static Onboarding toOnboarding(OnboardingRequest request) {
    TermAgreements termAgreements = toTermAgreements(request.agreements());
    Nickname nickname = new Nickname(request.nickname());
    return new Onboarding(termAgreements, nickname, request.profileImage());
  }

  public static UserProfileResponse toProfileResponse(UserProfile profile) {
    UserId userId = profile.userId();
    return new UserProfileResponse(
        userId.value(), profile.nickname(), profile.profileImage(), profile.onboarded());
  }

  private static TermAgreements toTermAgreements(TermAgreementsRequest request) {
    return new TermAgreements(
        Map.of(
            AGE_OVER_14, request.ageOver14(),
            SERVICE, request.termsOfService(),
            PRIVACY, request.privacyPolicy()));
  }
}
