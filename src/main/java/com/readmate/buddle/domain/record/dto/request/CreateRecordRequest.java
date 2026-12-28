package com.readmate.buddle.domain.record.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRecordRequest(

        @NotBlank
        @Size(max = 500)
        String content

) {
}