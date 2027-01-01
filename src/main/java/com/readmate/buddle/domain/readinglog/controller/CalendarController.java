package com.readmate.buddle.domain.readinglog.controller;

import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.service.ReadingLogService;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 캘린더는 별도 엔티티 없이 독서기록을 날짜별로 모아서 보여준다
@RestController
@RequestMapping("/calendar")
@RequiredArgsConstructor
@Tag(name = "캘린더", description = "월별 캘린더, 날짜 상세 API")
public class CalendarController {

  private final ReadingLogService readingLogService;

  @Operation(summary = "월별 캘린더 조회", description = "yearMonth: yyyy-MM. 날짜별 읽은 책 표지와 그달 리포트(읽은 쪽수, 완독 권수)를 조회합니다. 기록이 없는 날은 빠집니다.")
  @GetMapping
  public ApiResponse<GetCalendarResponse> getCalendar(
      @LoginUser UserId userId, @RequestParam String yearMonth) {
    return ApiResponse.success(readingLogService.getCalendar(userId.value(), yearMonth));
  }

  @Operation(summary = "날짜 상세 조회", description = "date: yyyy-MM-dd. 그날 읽은 책과 읽은 범위를 조회합니다.")
  @GetMapping("/{date}")
  public ApiResponse<GetReadingLogListResponse> getReadingLogList(
      @LoginUser UserId userId, @PathVariable String date) {
    return ApiResponse.success(readingLogService.getReadingLogList(userId.value(), date));
  }
}
