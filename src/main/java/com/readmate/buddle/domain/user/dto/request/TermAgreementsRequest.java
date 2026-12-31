package com.readmate.buddle.domain.user.dto.request;

import jakarta.validation.constraints.NotNull;

public record TermAgreementsRequest(
    @NotNull Boolean ageOver14, @NotNull Boolean termsOfService, @NotNull Boolean privacyPolicy) {}
