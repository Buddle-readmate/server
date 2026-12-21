package com.readmate.buddle.domain.room.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record JoinRoomRequest(

        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9]{6}")
        String inviteCode,

        @NotBlank
        @Pattern(regexp = "[0-9]{4}")
        String password

) {}