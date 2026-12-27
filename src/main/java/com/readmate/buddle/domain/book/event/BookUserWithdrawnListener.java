package com.readmate.buddle.domain.book.event;

import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.domain.user.event.UserWithdrawnEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// 회원 탈퇴: 탈퇴한 회원이 직접 등록한 책은 다른 사람의 방에서 쓰일 수 있어 남기고, 등록자만 비운다.
// 탈퇴와 같은 트랜잭션에서 실행되므로, 여기서 실패하면 탈퇴도 함께 롤백된다.
@Component
@RequiredArgsConstructor
public class BookUserWithdrawnListener {

  private final BookService bookService;

  @EventListener
  public void handle(UserWithdrawnEvent event) {
    bookService.clearRegisteredUser(event.userId().value());
  }
}
