package com.readmate.buddle.domain.user.dto.request;

import com.readmate.buddle.domain.user.entity.Nickname;
import com.readmate.buddle.domain.user.entity.ProfileImage;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
    @Size(min = 1, max = Nickname.MAX_LENGTH) String nickname, ProfileImage profileImage) {}
