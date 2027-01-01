package com.readmate.buddle.domain.user.controller;

import com.readmate.buddle.domain.user.converter.ReadingGoalConverter;
import com.readmate.buddle.domain.user.converter.UserConverter;
import com.readmate.buddle.domain.user.converter.UserSettingsConverter;
import com.readmate.buddle.domain.user.dto.request.NotificationSettingsUpdateRequest;
import com.readmate.buddle.domain.user.dto.request.OnboardingRequest;
import com.readmate.buddle.domain.user.dto.request.ProfileUpdateRequest;
import com.readmate.buddle.domain.user.dto.request.ReadingGoalRequest;
import com.readmate.buddle.domain.user.dto.response.NotificationSettingsResponse;
import com.readmate.buddle.domain.user.dto.response.ReadingGoalProgressResponse;
import com.readmate.buddle.domain.user.dto.response.UserProfileResponse;
import com.readmate.buddle.domain.user.dto.response.UserSettingsResponse;
import com.readmate.buddle.domain.user.entity.GoalYear;
import com.readmate.buddle.domain.user.entity.NotificationSettings;
import com.readmate.buddle.domain.user.entity.NotificationSettingsUpdate;
import com.readmate.buddle.domain.user.entity.Onboarding;
import com.readmate.buddle.domain.user.entity.ProfileUpdate;
import com.readmate.buddle.domain.user.entity.ReadingGoalProgress;
import com.readmate.buddle.domain.user.entity.TargetBookCount;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserProfile;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;
import com.readmate.buddle.domain.user.service.OnboardingService;
import com.readmate.buddle.domain.user.service.ReadingGoalService;
import com.readmate.buddle.domain.user.service.UserService;
import com.readmate.buddle.domain.user.service.UserSettingsService;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "회원 프로필, 온보딩, 설정, 독서 목표 API")
@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;
  private final OnboardingService onboardingService;
  private final UserSettingsService userSettingsService;
  private final ReadingGoalService readingGoalService;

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

  @Operation(summary = "설정 조회", description = "알림 수신 여부와 올해 독서 목표를 조회합니다.")
  @GetMapping("/settings")
  public ApiResponse<UserSettingsResponse> getSettings(@LoginUser UserId userId) {
    UserSettingsInfo settings = userSettingsService.getSettings(userId);
    UserSettingsResponse response = UserSettingsConverter.toSettingsResponse(settings);
    return ApiResponse.success(response);
  }

  @Operation(summary = "알림 설정 변경", description = "새 이야기, 답글 알림 중 보낸 항목만 바꿉니다.")
  @PatchMapping("/settings/notifications")
  public ApiResponse<NotificationSettingsResponse> updateNotification(
      @LoginUser UserId userId, @RequestBody NotificationSettingsUpdateRequest request) {
    NotificationSettingsUpdate update = UserSettingsConverter.toNotificationUpdate(request);
    NotificationSettings settings = userSettingsService.updateNotification(userId, update);
    NotificationSettingsResponse response = UserSettingsConverter.toNotificationResponse(settings);
    return ApiResponse.success(response);
  }

  @Operation(summary = "연간 독서 목표 조회", description = "목표 권수, 완독 권수, 진행률을 조회합니다.")
  @GetMapping("/reading-goals/{year}")
  public ApiResponse<ReadingGoalProgressResponse> getReadingGoal(
      @LoginUser UserId userId, @PathVariable int year) {
    ReadingGoalProgress progress = readingGoalService.getProgress(userId, new GoalYear(year));
    ReadingGoalProgressResponse response = ReadingGoalConverter.toProgressResponse(progress);
    return ApiResponse.success(response);
  }

  @Operation(summary = "연간 독서 목표 설정", description = "올해 목표 권수를 정하고 진행률을 다시 계산합니다.")
  @PutMapping("/reading-goals/{year}")
  public ApiResponse<ReadingGoalProgressResponse> setReadingGoal(
      @LoginUser UserId userId,
      @PathVariable int year,
      @RequestBody @Valid ReadingGoalRequest request) {
    TargetBookCount targetBookCount = ReadingGoalConverter.toTargetBookCount(request);
    ReadingGoalProgress progress =
        readingGoalService.setGoal(userId, new GoalYear(year), targetBookCount);
    ReadingGoalProgressResponse response = ReadingGoalConverter.toProgressResponse(progress);
    return ApiResponse.success(response);
  }
}
