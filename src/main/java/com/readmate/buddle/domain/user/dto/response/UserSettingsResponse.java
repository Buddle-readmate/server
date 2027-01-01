package com.readmate.buddle.domain.user.dto.response;

public record UserSettingsResponse(
    NotificationSettingsResponse notification, YearlyReadingGoalResponse readingGoal) {}
