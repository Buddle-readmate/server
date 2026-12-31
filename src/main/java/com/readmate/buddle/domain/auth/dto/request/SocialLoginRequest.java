package com.readmate.buddle.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record SocialLoginRequest(
    @NotBlank String code,
    @Schema(
            description =
                "로그인 시작 시 사용한 콜백 주소. 생략하면 기본 주소(Vercel) 사용. "
                    + "구글은 /oauth/google/callback, 카카오는 /oauth/kakao/callback",
            example = "http://localhost:3000/oauth/{google|kakao}/callback")
        String redirectUri) {}
