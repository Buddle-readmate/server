package com.readmate.buddle.domain.user.service;

import com.readmate.buddle.domain.user.entity.Onboarding;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;

public interface OnboardingService {

  UserProfile complete(UserId userId, Onboarding onboarding);
}
