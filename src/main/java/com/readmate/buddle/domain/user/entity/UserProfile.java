package com.readmate.buddle.domain.user.entity;

public record UserProfile(
    UserId userId, String nickname, ProfileImage profileImage, boolean onboarded) {}
