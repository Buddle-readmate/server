package com.readmate.buddle.domain.story.dto.response;

import java.util.List;

public record StoryListResponse(
        List<StoryListItemResponse> stories
) {
}