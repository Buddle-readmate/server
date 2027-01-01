package com.readmate.buddle.domain.user.controller;

import com.readmate.buddle.domain.user.converter.UserSettingsConverter;
import com.readmate.buddle.domain.user.dto.response.UserSettingsResponse;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.entity.UserSettingsInfo;
import com.readmate.buddle.domain.user.service.UserSettingsService;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User Settings", description = "회원 설정 API")
@RestController
@RequestMapping("/users/me/settings")
@RequiredArgsConstructor
public class UserSettingsController {

  private final UserSettingsService userSettingsService;

  @Operation(summary = "설정 조회", description = "알림 수신 여부와 올해 독서 목표를 조회합니다.")
  @GetMapping
  public ApiResponse<UserSettingsResponse> getSettings(@LoginUser UserId userId) {
    UserSettingsInfo settings = userSettingsService.getSettings(userId);
    UserSettingsResponse response = UserSettingsConverter.toSettingsResponse(settings);
    return ApiResponse.success(response);
  }
}
