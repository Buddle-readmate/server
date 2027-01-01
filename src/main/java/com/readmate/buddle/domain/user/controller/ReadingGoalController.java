package com.readmate.buddle.domain.user.controller;

import com.readmate.buddle.domain.user.converter.ReadingGoalConverter;
import com.readmate.buddle.domain.user.dto.request.ReadingGoalRequest;
import com.readmate.buddle.domain.user.dto.response.ReadingGoalProgressResponse;
import com.readmate.buddle.domain.user.entity.GoalYear;
import com.readmate.buddle.domain.user.entity.ReadingGoalProgress;
import com.readmate.buddle.domain.user.entity.TargetBookCount;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.domain.user.service.ReadingGoalService;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Reading Goal", description = "연간 독서 목표 API")
@RestController
@RequestMapping("/users/me/reading-goals")
@RequiredArgsConstructor
public class ReadingGoalController {

  private final ReadingGoalService readingGoalService;

  @Operation(summary = "연간 독서 목표 조회", description = "목표 권수, 완독 권수, 진행률을 조회합니다.")
  @GetMapping("/{year}")
  public ApiResponse<ReadingGoalProgressResponse> getProgress(
      @LoginUser UserId userId, @PathVariable int year) {
    ReadingGoalProgress progress = readingGoalService.getProgress(userId, new GoalYear(year));
    ReadingGoalProgressResponse response = ReadingGoalConverter.toProgressResponse(progress);
    return ApiResponse.success(response);
  }

  @Operation(summary = "연간 독서 목표 설정", description = "올해 목표 권수를 정하고 진행률을 다시 계산합니다.")
  @PutMapping("/{year}")
  public ApiResponse<ReadingGoalProgressResponse> setGoal(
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
