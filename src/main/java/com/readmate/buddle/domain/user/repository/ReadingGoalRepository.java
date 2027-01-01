package com.readmate.buddle.domain.user.repository;

import com.readmate.buddle.domain.user.entity.ReadingGoal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingGoalRepository extends JpaRepository<ReadingGoal, Long> {

  Optional<ReadingGoal> findByUserIdAndGoalYear(Long userId, int goalYear);

  void deleteByUserId(Long userId);
}
