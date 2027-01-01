package com.readmate.buddle.domain.room.dto.response;

import com.readmate.buddle.domain.user.entity.ProfileImage;

public record RoomMemberResponse(
        Long userId,
        String nickname,
        ProfileImage profileImage,
        boolean isOwner
) {
}