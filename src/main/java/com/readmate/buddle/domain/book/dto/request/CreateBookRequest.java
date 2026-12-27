package com.readmate.buddle.domain.book.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// isbn이 있으면 검색한 책, 없으면 직접 등록한 책
public record CreateBookRequest(
    @Size(max = 30) String isbn,
    @NotBlank @Size(max = 255) String title,
    @NotBlank @Size(max = 255) String author,
    @Size(max = 100) String publisher,
    @Size(max = 500) String coverImageUrl) {

  public boolean isCustom() {
    return isbn == null || isbn.isBlank();
  }
}
