package com.readmate.buddle.domain.room.dto.response;

// 교환독서방 목록의 개별 방 정보
public record RoomListItemResponse(
        Long roomId,
        String name,
        Long bookId,
        String bookTitle,
        String author,
        String coverImageUrl,
        int totalPage,
        int memberCount,
        int progress,
        boolean roomsEnd
) {
}