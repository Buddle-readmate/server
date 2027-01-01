package com.readmate.buddle.domain.room.dto.response;

public record CreateRoomResponse(
        Long roomId,
        String inviteCode
) {}