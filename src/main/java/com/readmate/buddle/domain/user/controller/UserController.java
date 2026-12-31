package com.readmate.buddle.domain.user.controller;

import com.readmate.buddle.domain.user.converter.UserConverter;
import com.readmate.buddle.domain.user.dto.response.UserProfileResponse;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;
import com.readmate.buddle.domain.user.service.UserService;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "회원 API")
@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @Operation(summary = "내 프로필 조회", description = "닉네임, 책짹이 프로필, 온보딩 여부를 조회합니다.")
  @GetMapping
  public ApiResponse<UserProfileResponse> getProfile(@LoginUser UserId userId) {
    UserProfile profile = userService.getProfile(userId);
    UserProfileResponse response = UserConverter.toProfileResponse(profile);
    return ApiResponse.success(response);
  }
}
