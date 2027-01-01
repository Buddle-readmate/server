package com.readmate.buddle.domain.readinglog.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

// 오늘 기록하기(기능 53)·지난 날짜 기록 추가(기능 87). readDate가 없으면 오늘로 기록한다.
// 쪽 범위(1 ≤ 시작 쪽 ≤ 끝 쪽 ≤ 총 쪽수)는 서비스에서 확인한다
public record CreateReadingLogRequest(
    @NotNull Long userBookId,
    LocalDate readDate,
    @NotNull Integer startPage,
    @NotNull Integer endPage) {
}
