package com.readmate.buddle.domain.user.service.impl;

import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_NOT_FOUND;

import com.readmate.buddle.domain.user.entity.Onboarding;
import com.readmate.buddle.domain.user.entity.TermAgreements;
import com.readmate.buddle.domain.user.entity.User;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;
import com.readmate.buddle.domain.user.entity.UserSettings;
import com.readmate.buddle.domain.user.repository.UserRepository;
import com.readmate.buddle.domain.user.repository.UserSettingsRepository;
import com.readmate.buddle.domain.user.repository.UserTermAgreementRepository;
import com.readmate.buddle.domain.user.service.OnboardingService;
import com.readmate.buddle.global.exception.BusinessException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OnboardingServiceImpl implements OnboardingService {

  private final UserRepository userRepository;
  private final UserTermAgreementRepository userTermAgreementRepository;
  private final UserSettingsRepository userSettingsRepository;

  @Override
  @Transactional
  public UserProfile complete(UserId userId, Onboarding onboarding) {
    TermAgreements termAgreements = onboarding.termAgreements();
    termAgreements.validateRequiredTerms();
    User user = findUserWithLock(userId);
    user.completeOnboarding(onboarding.nickname(), onboarding.profileImage());
    userTermAgreementRepository.saveAll(termAgreements.toEntities(userId));
    userSettingsRepository.save(UserSettings.createDefault(userId));
    return user.toProfile();
  }

  private User findUserWithLock(UserId userId) {
    Optional<User> user = userRepository.findWithLockById(userId.value());
    return user.orElseThrow(() -> new BusinessException(USER_NOT_FOUND));
  }
}
