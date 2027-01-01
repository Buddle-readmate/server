package com.readmate.buddle.domain.user.repository;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

import com.readmate.buddle.domain.user.entity.SocialProvider;
import com.readmate.buddle.domain.user.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByProviderAndProviderId(SocialProvider provider, String providerId);

  @Lock(PESSIMISTIC_WRITE)
  Optional<User> findWithLockById(Long id);
}
