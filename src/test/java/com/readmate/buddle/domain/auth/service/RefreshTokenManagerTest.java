package com.readmate.buddle.domain.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.readmate.buddle.domain.auth.entity.RefreshToken;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.exception.BusinessException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RefreshTokenManagerTest {

  private static final int THREAD_COUNT = 10;

  @Autowired private RefreshTokenManager refreshTokenManager;

  @Test
  @DisplayName("발급한 refresh token을 소비하면 회원 ID가 나온다")
  void consumeReturnsUserId() {
    UserId userId = new UserId(1L);
    RefreshToken refreshToken = refreshTokenManager.issue(userId);

    assertThat(refreshTokenManager.consume(refreshToken.token())).isEqualTo(userId);
  }

  @Test
  @DisplayName("한 번 소비한 refresh token은 다시 소비할 수 없다")
  void consumedTokenCannotBeReused() {
    RefreshToken refreshToken = refreshTokenManager.issue(new UserId(1L));
    refreshTokenManager.consume(refreshToken.token());

    assertThatThrownBy(() -> refreshTokenManager.consume(refreshToken.token()))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  @DisplayName("같은 refresh token으로 동시에 소비해도 하나만 성공한다")
  void concurrentConsumeSucceedsOnlyOnce() throws InterruptedException {
    RefreshToken refreshToken = refreshTokenManager.issue(new UserId(1L));
    ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
    CountDownLatch startSignal = new CountDownLatch(1);
    CountDownLatch finishSignal = new CountDownLatch(THREAD_COUNT);
    AtomicInteger successCount = new AtomicInteger();

    for (int count = 0; count < THREAD_COUNT; count++) {
      executor.submit(() -> consumeTogether(refreshToken, startSignal, finishSignal, successCount));
    }
    startSignal.countDown();
    finishSignal.await();

    assertThat(successCount.get()).isEqualTo(1);
  }

  private void consumeTogether(
      RefreshToken refreshToken,
      CountDownLatch startSignal,
      CountDownLatch finishSignal,
      AtomicInteger successCount) {
    try {
      startSignal.await();
      refreshTokenManager.consume(refreshToken.token());
      successCount.incrementAndGet();
    } catch (BusinessException | InterruptedException exception) {
      // 이미 다른 스레드가 소비한 경우: 실패가 정상
    } finally {
      finishSignal.countDown();
    }
  }
}
