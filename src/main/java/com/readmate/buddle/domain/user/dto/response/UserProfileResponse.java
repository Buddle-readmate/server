package com.readmate.buddle.domain.user.dto.response;

import com.readmate.buddle.domain.user.entity.ProfileImage;

public record UserProfileResponse(
    Long userId, String nickname, ProfileImage profileImage, boolean onboarded) {}
