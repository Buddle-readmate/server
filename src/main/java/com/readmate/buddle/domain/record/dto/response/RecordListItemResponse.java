package com.readmate.buddle.domain.record.dto.response;

import com.readmate.buddle.domain.user.entity.ProfileImage;

import java.time.LocalDateTime;

public record RecordListItemResponse(
        Long recordId,
        Long userId,
        String nickname,
        ProfileImage profileImage,
        String content,
        boolean isMine,
        long reactionCount,
        boolean hasMyReaction,
        long commentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}