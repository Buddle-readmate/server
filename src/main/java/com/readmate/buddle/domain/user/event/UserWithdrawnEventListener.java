package com.readmate.buddle.domain.user.event;

import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.repository.ReadingGoalRepository;
import com.readmate.buddle.domain.user.repository.UserSettingsRepository;
import com.readmate.buddle.domain.user.repository.UserTermAgreementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserWithdrawnEventListener {

  private final UserTermAgreementRepository userTermAgreementRepository;
  private final UserSettingsRepository userSettingsRepository;
  private final ReadingGoalRepository readingGoalRepository;

  @EventListener
  public void deleteUserData(UserWithdrawnEvent event) {
    UserId userId = event.userId();
    userTermAgreementRepository.deleteByUserId(userId.value());
    userSettingsRepository.deleteByUserId(userId.value());
    readingGoalRepository.deleteByUserId(userId.value());
  }
}
