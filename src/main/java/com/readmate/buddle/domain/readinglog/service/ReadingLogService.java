package com.readmate.buddle.domain.readinglog.service;

import com.readmate.buddle.domain.readinglog.dto.request.CreateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.request.UpdateReadingLogRequest;
import com.readmate.buddle.domain.readinglog.dto.response.GetBookReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetCalendarResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogListResponse;
import com.readmate.buddle.domain.readinglog.dto.response.GetReadingLogResponse;
import java.time.LocalDate;

public interface ReadingLogService {

  // 오늘 기록하기 (기능 53)·지난 날짜 기록 추가 (기능 87). 같은 날 같은 책은 덮어쓴다
  GetReadingLogResponse createReadingLog(Long userId, CreateReadingLogRequest request);

  // 독서기록 수정 (기능 31). 진행률을 다시 계산한다
  GetReadingLogResponse updateReadingLog(Long userId, Long readingLogId,
      UpdateReadingLogRequest request);

  // 독서기록 삭제 (기능 31). 진행률을 다시 계산한다
  void deleteReadingLog(Long userId, Long readingLogId);

  // 캘린더 날짜 상세 (기능 36). date: yyyy-MM-dd
  GetReadingLogListResponse getReadingLogList(Long userId, String date);

  // 책 상세 "내 독서 기록" 탭 (기능 85)
  GetBookReadingLogListResponse getBookReadingLogList(Long userId, Long userBookId);

  // 월별 캘린더 + 월 독서 리포트 (기능 41, 86). yearMonth: yyyy-MM
  GetCalendarResponse getCalendar(Long userId, String yearMonth);

  // 방 안 기록으로 진도 반영 (기능 34). 기록 도메인이 호출한다.
  // 진도보다 클 때만 진도를 올리고, 그날 독서기록(이전 진도+1 ~ page)을 남긴다
  void recordRoomPage(Long userId, Long bookId, int page, LocalDate readDate);
}
