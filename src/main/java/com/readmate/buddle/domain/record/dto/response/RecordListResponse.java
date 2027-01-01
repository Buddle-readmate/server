package com.readmate.buddle.domain.record.dto.response;

import java.util.List;

public record RecordListResponse(
        Long storyId,
        boolean hasMyRecord,
        List<RecordListItemResponse> records
) {
}