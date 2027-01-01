package com.readmate.buddle.domain.room.dto.response;

import java.util.List;

// 교환독서방 목록 조회 응답
public record RoomListResponse(
        List<RoomListItemResponse> rooms
) {
}