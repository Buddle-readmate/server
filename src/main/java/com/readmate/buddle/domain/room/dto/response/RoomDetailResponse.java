package com.readmate.buddle.domain.room.dto.response;

import java.util.List;

// 교환독서방 상세 조회 응답
public record RoomDetailResponse(
        Long roomId,
        String name,
        boolean isOwner,
        boolean roomsEnd,
        Long bookId,
        String bookTitle,
        String author,
        String coverImageUrl,
        int totalPage,
        int dailyGoalPage,
        int memberCount,
        int progress,
        List<RoomMemberProgressResponse> members
) {
}