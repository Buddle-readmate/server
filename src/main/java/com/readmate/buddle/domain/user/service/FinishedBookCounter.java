package com.readmate.buddle.domain.user.service;

import com.readmate.buddle.domain.user.entity.UserId;
import java.time.Year;

public interface FinishedBookCounter {

  int count(UserId userId, Year year);
}
