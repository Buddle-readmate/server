package com.readmate.buddle.domain.readinglog.dto.response;

import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import java.time.LocalDate;

// 기록 저장·수정 후 갱신된 진도까지 함께 내려준다
public record GetReadingLogResponse(
    Long readingLogId,
    Long userBookId,
    LocalDate readDate,
    int startPage,
    int endPage,
    int currentPage,
    int totalPage,
    int progressRate,
    ReadingStatus readingStatus) {
}
