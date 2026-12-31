package com.readmate.buddle.domain.user.repository;

import com.readmate.buddle.domain.user.entity.UserTermAgreement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserTermAgreementRepository extends JpaRepository<UserTermAgreement, Long> {

  void deleteByUserId(Long userId);
}
