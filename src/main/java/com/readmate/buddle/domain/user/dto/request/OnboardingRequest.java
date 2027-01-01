package com.readmate.buddle.domain.user.dto.request;

import com.readmate.buddle.domain.user.entity.Nickname;
import com.readmate.buddle.domain.user.entity.ProfileImage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OnboardingRequest(
    @NotNull @Valid TermAgreementsRequest agreements,
    @NotBlank @Size(min = Nickname.MIN_LENGTH, max = Nickname.MAX_LENGTH) String nickname,
    @NotNull ProfileImage profileImage) {}
