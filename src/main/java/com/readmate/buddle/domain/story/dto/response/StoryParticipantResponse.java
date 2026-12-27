package com.readmate.buddle.domain.story.dto.response;

import com.readmate.buddle.domain.user.entity.ProfileImage;

public record StoryParticipantResponse(
        Long userId,
        String nickname,
        ProfileImage profileImage
) {
}