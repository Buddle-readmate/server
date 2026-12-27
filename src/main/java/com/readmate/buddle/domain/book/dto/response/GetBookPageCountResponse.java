package com.readmate.buddle.domain.book.dto.response;

// totalPage가 null이면 국립중앙도서관에 쪽수 정보가 없다는 뜻 → 프론트에서 직접 입력을 받는다
public record GetBookPageCountResponse(String isbn, Integer totalPage) {
}
