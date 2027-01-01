package com.readmate.buddle.domain.story.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateStoryRequest(

        @Positive
        Integer page,

        @Size(max = 200)
        @Pattern(regexp = "(?s).*\\S.*")
        String question

) {
}