package com.readmate.buddle.domain.shelf.service;

import com.readmate.buddle.domain.shelf.dto.request.CreateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.request.UpdateShelfRequest;
import com.readmate.buddle.domain.shelf.dto.response.CreateShelfResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfListResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse;
import com.readmate.buddle.domain.shelf.entity.ReadingStatus;
import com.readmate.buddle.domain.shelf.entity.UserBook;

import java.util.List;
import java.util.Map;

public interface ShelfService {

  // 책장에 책 담기 (기능 33)
  CreateShelfResponse createShelf(Long userId, CreateShelfRequest request);

  // 책장 책 상세 (기능 37)
  GetShelfResponse getShelf(Long userId, Long userBookId);

  // 상태별 책장 (기능 10, 35, 55). status가 null이면 전체.
  // year가 있으면 그해에 다 읽은 책만 (기능 82)
  GetShelfListResponse getShelfList(Long userId, ReadingStatus status, Integer year);

  // 상태·내 총 쪽수 수정 (기능 46), 직접 등록한 책의 제목·저자 수정 (기능 84)
  GetShelfResponse updateShelf(Long userId, Long userBookId, UpdateShelfRequest request);

  // 책장에서 책 삭제 (기능 58)
  void deleteShelf(Long userId, Long userBookId);

  // 다른 도메인(독서기록)이 쓸 내 책장 책 조회
  UserBook getMyUserBook(Long userId, Long userBookId);

  // 회원 탈퇴 (기능 4): 그 회원의 책장과 독서기록을 모두 지운다
  void deleteAllByUser(Long userId);

  // 방 참여 시 책장에 없는 책 자동 추가
  void addBookIfAbsent(Long userId, Long bookId, int totalPage);

  // 교환독서방 멤버별 현재 독서 쪽수 조회
  Map<Long, Integer> getCurrentPages(List<Long> userIds, Long bookId);

  // 여러 도서에 대한 사용자별 현재 독서 쪽수 일괄 조회
  Map<Long, Map<Long, Integer>> getCurrentPagesByBooks(
          List<Long> userIds,
          List<Long> bookIds
  );
}
