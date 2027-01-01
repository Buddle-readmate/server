package com.readmate.buddle.domain.user.dto.request;

import com.readmate.buddle.domain.user.entity.TargetBookCount;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReadingGoalRequest(
    @NotNull @Min(TargetBookCount.MIN) @Max(TargetBookCount.MAX) Integer targetBookCount) {}
