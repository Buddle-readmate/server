package com.readmate.buddle.domain.shelf.service.impl;

import static com.readmate.buddle.domain.shelf.entity.ReadingStatus.FINISHED;

import com.readmate.buddle.domain.shelf.repository.UserBookRepository;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.service.FinishedBookCounter;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ShelfFinishedBookCounter implements FinishedBookCounter {

  private final UserBookRepository userBookRepository;

  @Override
  @Transactional(readOnly = true)
  public int count(UserId userId, Year year) {
    LocalDate startDate = year.atDay(1);
    YearMonth december = year.atMonth(Month.DECEMBER);
    long finishedBookCount =
        userBookRepository.countByUserIdAndReadingStatusAndFinishedAtBetween(
            userId.value(), FINISHED, startDate, december.atEndOfMonth());
    return Math.toIntExact(finishedBookCount);
  }
}
