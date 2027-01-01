package com.readmate.buddle.domain.room.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoomTest {

    private Room room;

    @BeforeEach
    void setUp() {
        room = Room.create(
                1L,
                1L,
                "진행률 테스트",
                300,
                "ABC123",
                "1234",
                20
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "100, 33",
            "150, 50",
            "250, 83",
            "300, 100",
            "350, 100"
    })
    @DisplayName("방 총 쪽수를 기준으로 개인 진행률을 계산한다")
    void calculateProgress(int currentPage, int expected) {
        assertEquals(expected, room.calculateProgress(currentPage));
    }

    @Test
    @DisplayName("멤버들의 현재 쪽수 평균을 기준으로 방 진행률을 계산한다")
    void calculateRoomProgress() {
        assertEquals(
                66,
                room.calculateRoomProgress(List.of(100, 200, 300))
        );
    }

    @Test
    @DisplayName("모든 멤버의 현재 쪽수가 0이면 방 진행률은 0%이다")
    void calculateRoomProgressWithZeroPages() {
        assertEquals(
                0,
                room.calculateRoomProgress(List.of(0, 0, 0))
        );
    }

    @Test
    @DisplayName("모든 멤버가 완독하면 방 진행률은 100%이다")
    void calculateRoomProgressWhenCompleted() {
        assertEquals(
                100,
                room.calculateRoomProgress(List.of(300, 300, 300))
        );
    }

    @Test
    @DisplayName("방 전체 진행률은 100%를 초과하지 않는다")
    void calculateRoomProgressOverLimit() {
        assertEquals(
                100,
                room.calculateRoomProgress(List.of(350, 400, 300))
        );
    }

    @Test
    @DisplayName("멤버가 없으면 방 진행률은 0%이다")
    void calculateRoomProgressWithoutMembers() {
        assertEquals(
                0,
                room.calculateRoomProgress(List.of())
        );
    }

    @Test
    @DisplayName("현재 쪽수를 개별 제한하지 않고 평균을 계산한다")
    void calculateRoomProgressWithMixedPages() {
        assertEquals(
                100,
                room.calculateRoomProgress(List.of(400, 200))
        );
    }
}