package com.readmate.buddle.domain.user.repository;

import com.readmate.buddle.domain.user.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {

  void deleteByUserId(Long userId);
}
