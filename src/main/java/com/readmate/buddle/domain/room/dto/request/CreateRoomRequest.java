package com.readmate.buddle.domain.room.dto.request;

import jakarta.validation.constraints.*;

public record CreateRoomRequest(

        @NotNull
        @Positive
        Long bookId,

        @NotBlank
        @Size(max = 20)
        String name,

        @NotNull
        @Positive
        Integer totalPage,

        @NotBlank
        @Pattern(regexp = "[0-9]{4}")
        String password,

        @NotNull
        @Positive
        Integer dailyGoalPage

) {}