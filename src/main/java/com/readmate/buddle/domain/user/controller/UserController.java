package com.readmate.buddle.domain.user.controller;

import com.readmate.buddle.domain.user.converter.UserConverter;
import com.readmate.buddle.domain.user.dto.request.OnboardingRequest;
import com.readmate.buddle.domain.user.dto.request.ProfileUpdateRequest;
import com.readmate.buddle.domain.user.dto.response.UserProfileResponse;
import com.readmate.buddle.domain.user.entity.Onboarding;
import com.readmate.buddle.domain.user.entity.ProfileUpdate;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;
import com.readmate.buddle.domain.user.service.OnboardingService;
import com.readmate.buddle.domain.user.service.UserService;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "회원 API")
@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;
  private final OnboardingService onboardingService;

  @Operation(summary = "내 프로필 조회", description = "닉네임, 책짹이 프로필, 온보딩 여부를 조회합니다.")
  @GetMapping
  public ApiResponse<UserProfileResponse> getProfile(@LoginUser UserId userId) {
    UserProfile profile = userService.getProfile(userId);
    UserProfileResponse response = UserConverter.toProfileResponse(profile);
    return ApiResponse.success(response);
  }

  @Operation(summary = "프로필 수정", description = "닉네임, 책짹이 프로필 중 보낸 항목만 바꿉니다.")
  @PatchMapping
  public ApiResponse<UserProfileResponse> updateProfile(
      @LoginUser UserId userId, @RequestBody @Valid ProfileUpdateRequest request) {
    ProfileUpdate profileUpdate = UserConverter.toProfileUpdate(request);
    UserProfile profile = userService.updateProfile(userId, profileUpdate);
    UserProfileResponse response = UserConverter.toProfileResponse(profile);
    return ApiResponse.success(response);
  }

  @Operation(summary = "온보딩", description = "약관 동의, 닉네임, 책짹이 프로필을 저장하고 가입을 완료합니다.")
  @PostMapping("/onboarding")
  public ApiResponse<UserProfileResponse> completeOnboarding(
      @LoginUser UserId userId, @RequestBody @Valid OnboardingRequest request) {
    Onboarding onboarding = UserConverter.toOnboarding(request);
    UserProfile profile = onboardingService.complete(userId, onboarding);
    UserProfileResponse response = UserConverter.toProfileResponse(profile);
    return ApiResponse.success(response);
  }
}
