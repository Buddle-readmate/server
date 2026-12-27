package com.readmate.buddle.domain.story.dto.response;

public record UpdateStoryResponse(
        Long storyId,
        int page,
        String question
) {
}