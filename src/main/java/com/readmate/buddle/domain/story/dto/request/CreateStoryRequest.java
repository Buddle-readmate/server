package com.readmate.buddle.domain.story.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateStoryRequest(

        @NotNull
        @Positive
        Integer page,

        @NotBlank
        @Size(max = 300)
        String quote,

        @NotBlank
        @Size(max = 200)
        String question

) {
}