package com.readmate.buddle.domain.user.dto.response;

public record ReadingGoalProgressResponse(
    int year, Integer targetBookCount, int finishedBookCount, Integer progressRate) {}
