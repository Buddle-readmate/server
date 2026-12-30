package com.readmate.buddle.domain.readinglog.controller;

import com.readmate.buddle.domain.readinglog.dto.request.CreateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.request.UpdateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.response.GetBookReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogResponse;
import com.readmate.buddle.domain.readinglog.service.ReadingLogService;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reading-logs")
@RequiredArgsConstructor
@Tag(name = "독서기록", description = "오늘 기록하기, 지난 날짜 기록, 책별 독서기록, 독서기록 수정·삭제 API")
public class ReadingLogController {

  private final ReadingLogService readingLogService;

  // 같은 날 같은 책은 덮어쓰기라 새로 만들어도 200으로 응답한다
  @Operation(summary = "오늘 기록하기 / 지난 날짜 기록 추가", description = "그날 읽은 범위(시작 쪽~끝 쪽)를 기록합니다. readDate가 없으면 오늘이고, 미래 날짜는 안 됩니다. 같은 날 같은 책은 덮어씁니다.")
  @PostMapping
  public ApiResponse<GetReadingLogResponse> createReadingLog(
      @LoginUser UserId userId, @RequestBody @Valid CreateReadingLogRequest request) {
    return ApiResponse.success(readingLogService.createReadingLog(userId.value(), request));
  }

  @Operation(summary = "책별 독서기록 조회", description = "책 상세의 내 독서 기록 탭입니다. 최근 날짜부터 날짜별 읽은 범위를 조회합니다.")
  @GetMapping
  public ApiResponse<GetBookReadingLogListResponse> getBookReadingLogList(
      @LoginUser UserId userId, @RequestParam Long userBookId) {
    return ApiResponse.success(
        readingLogService.getBookReadingLogList(userId.value(), userBookId));
  }

  @Operation(summary = "독서기록 수정", description = "수정 후 진행률을 다시 계산합니다.")
  @PatchMapping("/{readingLogId}")
  public ApiResponse<GetReadingLogResponse> updateReadingLog(
      @LoginUser UserId userId,
      @PathVariable Long readingLogId,
      @RequestBody @Valid UpdateReadingLogRequest request) {
    return ApiResponse.success(
        readingLogService.updateReadingLog(userId.value(), readingLogId, request));
  }

  @Operation(summary = "독서기록 삭제", description = "삭제 후 진행률을 다시 계산합니다.")
  @DeleteMapping("/{readingLogId}")
  public ApiResponse<Void> deleteReadingLog(
      @LoginUser UserId userId, @PathVariable Long readingLogId) {
    readingLogService.deleteReadingLog(userId.value(), readingLogId);
    return ApiResponse.success(null);
  }
}
