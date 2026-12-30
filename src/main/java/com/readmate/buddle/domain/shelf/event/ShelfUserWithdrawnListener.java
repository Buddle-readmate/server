package com.readmate.buddle.domain.shelf.event;

import com.readmate.buddle.domain.shelf.service.ShelfService;
import com.readmate.buddle.domain.user.event.UserWithdrawnEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// 회원 탈퇴 (기능 4): 탈퇴한 회원의 책장과 독서기록을 지운다.
// 탈퇴와 같은 트랜잭션에서 실행되므로, 여기서 실패하면 탈퇴도 함께 롤백된다.
@Component
@RequiredArgsConstructor
public class ShelfUserWithdrawnListener {

  private final ShelfService shelfService;

  @EventListener
  public void handle(UserWithdrawnEvent event) {
    shelfService.deleteAllByUser(event.userId().value());
  }
}
