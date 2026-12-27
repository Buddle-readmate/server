package com.readmate.buddle.domain.shelf.dto.request;

import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 바꿀 필드만 보낸다. 보내지 않은(null) 필드는 그대로 둔다. 총 쪽수(1 이상)는 서비스에서 확인한다.
// 도서 정보 수정 (기능 84): API로 담은 책은 내 총 쪽수만, 직접 등록한 책은 제목·저자도 바꿀 수 있다
public record UpdateShelfRequest(
    ReadingStatus readingStatus,
    Integer totalPage,
    @Size(max = 255) @Pattern(regexp = ".*\\S.*") String title,
    @Size(max = 255) @Pattern(regexp = ".*\\S.*") String author) {
}
