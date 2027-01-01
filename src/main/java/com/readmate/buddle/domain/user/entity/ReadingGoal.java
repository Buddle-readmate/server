package com.readmate.buddle.domain.user.entity;

import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Year;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "reading_goals",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_reading_goals_user_id_goal_year",
            columnNames = {"user_id", "goal_year"}))
@NoArgsConstructor(access = PROTECTED)
public class ReadingGoal extends BaseEntity {

  @Id
  @GeneratedValue(strategy = IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(name = "goal_year", nullable = false)
  private int goalYear;

  @Column(name = "target_book_count", nullable = false)
  private int targetBookCount;

  public YearlyReadingGoal toYearlyReadingGoal() {
    return new YearlyReadingGoal(Year.of(goalYear), targetBookCount);
  }
}
