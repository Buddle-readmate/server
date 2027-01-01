package com.readmate.buddle.domain.readinglog.dto.request;

import jakarta.validation.constraints.NotNull;

// 쪽 범위(1 ≤ 시작 쪽 ≤ 끝 쪽 ≤ 총 쪽수)는 서비스에서 확인한다
public record UpdateReadingLogRequest(
    @NotNull Integer startPage,
    @NotNull Integer endPage) {
}
