package com.readmate.buddle.domain.shelf.dto.request;

import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import jakarta.validation.constraints.NotNull;

// 총 쪽수(1 이상)는 서비스에서 확인한다
public record CreateShelfRequest(
    @NotNull Long bookId,
    @NotNull ReadingStatus readingStatus,
    @NotNull Integer totalPage) {
}
