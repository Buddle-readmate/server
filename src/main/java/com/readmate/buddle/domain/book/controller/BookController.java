package com.readmate.buddle.domain.book.controller;

import static org.springframework.http.HttpStatus.CREATED;

import com.readmate.buddle.domain.book.dto.request.CreateBookRequest;
import com.readmate.buddle.domain.book.dto.response.CreateBookResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookPageCountResponse;
import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "책", description = "책 검색, 쪽수 조회, 책 등록 API")
public class BookController {

  private final BookService bookService;

  @Operation(summary = "책 검색", description = "카카오 책 검색 API로 책을 검색합니다. 첫 페이지에는 내가 직접 등록한 책(customBooks)도 함께 줍니다. page·size는 1~50입니다.")
  @GetMapping("/search")
  public ApiResponse<GetBookListResponse> getBookList(
      @LoginUser UserId userId,
      @RequestParam String query,
      @RequestParam(defaultValue = "1") @Min(1) @Max(50) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
    return ApiResponse.success(bookService.getBookList(userId.value(), query, page, size));
  }

  @Operation(summary = "총 쪽수 조회", description = "국립중앙도서관 API로 ISBN의 총 쪽수를 조회합니다. 없으면 totalPage가 null입니다.")
  @GetMapping("/page-count")
  public ApiResponse<GetBookPageCountResponse> getBookPageCount(@RequestParam String isbn) {
    return ApiResponse.success(bookService.getBookPageCount(isbn));
  }

  @Operation(summary = "책 등록", description = "검색한 책 또는 직접 등록한 책을 저장하고 bookId를 돌려줍니다.")
  @PostMapping
  @ResponseStatus(CREATED)
  public ApiResponse<CreateBookResponse> createBook(
      @LoginUser UserId userId, @RequestBody @Valid CreateBookRequest request) {
    return ApiResponse.success(CREATED, bookService.createBook(userId.value(), request));
  }
}
