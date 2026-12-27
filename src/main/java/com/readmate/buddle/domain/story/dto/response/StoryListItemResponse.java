package com.readmate.buddle.domain.story.dto.response;

import java.util.List;

public record StoryListItemResponse(
        Long storyId,
        int page,
        String quote,
        String question,
        long recordCount,
        boolean hasMyRecord,
        int participantCount,
        List<StoryParticipantResponse> participants
) {
}