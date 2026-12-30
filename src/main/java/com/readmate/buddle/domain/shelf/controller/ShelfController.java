package com.readmate.buddle.domain.shelf.controller;

import static org.springframework.http.HttpStatus.CREATED;

import com.readmate.buddle.domain.shelf.dto.request.CreateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.request.UpdateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.response.CreateShelfResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfListResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse;
import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.service.ShelfService;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shelf")
@RequiredArgsConstructor
@Tag(name = "책장", description = "책장 담기, 조회, 수정, 삭제 API")
public class ShelfController {

  private final ShelfService shelfService;

  @Operation(summary = "책장에 책 담기", description = "같은 책은 한 번만 담을 수 있습니다.")
  @PostMapping
  @ResponseStatus(CREATED)
  public ApiResponse<CreateShelfResponse> createShelf(
      @LoginUser UserId userId, @RequestBody @Valid CreateShelfRequest request) {
    return ApiResponse.success(CREATED, shelfService.createShelf(userId.value(), request));
  }

  @Operation(summary = "책장 목록 조회",
      description = "status가 없으면 전체, 있으면 그 상태의 책만 조회합니다. year가 있으면 그해에 다 읽은 책만 조회합니다.")
  @GetMapping
  public ApiResponse<GetShelfListResponse> getShelfList(
      @LoginUser UserId userId,
      @RequestParam(required = false) ReadingStatus status,
      @RequestParam(required = false) Integer year) {
    return ApiResponse.success(shelfService.getShelfList(userId.value(), status, year));
  }

  @Operation(summary = "책장 책 상세 조회")
  @GetMapping("/{userBookId}")
  public ApiResponse<GetShelfResponse> getShelf(
      @LoginUser UserId userId, @PathVariable Long userBookId) {
    return ApiResponse.success(shelfService.getShelf(userId.value(), userBookId));
  }

  @Operation(summary = "책장 책 수정 / 도서 정보 수정",
      description = "상태, 내 총 쪽수, 제목·저자(직접 등록한 본인의 책만) 중 바꿀 필드만 보냅니다.")
  @PatchMapping("/{userBookId}")
  public ApiResponse<GetShelfResponse> updateShelf(
      @LoginUser UserId userId,
      @PathVariable Long userBookId,
      @RequestBody @Valid UpdateShelfRequest request) {
    return ApiResponse.success(shelfService.updateShelf(userId.value(), userBookId, request));
  }

  @Operation(summary = "책장에서 책 삭제", description = "그 책의 독서기록도 함께 삭제됩니다.")
  @DeleteMapping("/{userBookId}")
  public ApiResponse<Void> deleteShelf(@LoginUser UserId userId, @PathVariable Long userBookId) {
    shelfService.deleteShelf(userId.value(), userBookId);
    return ApiResponse.success(null);
  }
}
