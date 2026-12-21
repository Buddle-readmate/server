package com.readmate.buddle.domain.room.dto.response;

import java.util.List;

public record RoomSettingsResponse(
        Long roomId,
        String name,
        String inviteCode,
        String password,
        List<RoomMemberResponse> members
) {
}