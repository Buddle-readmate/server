package com.readmate.buddle.domain.room.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Getter;

import java.util.List;

@Entity
@Table(
        name = "rooms",
        uniqueConstraints =
        @UniqueConstraint(
                name = "uk_rooms_invite_code",
                columnNames = {"invite_code"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Room extends BaseEntity {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Getter
    @Column(name = "user_id")
    private Long userId;

    @Getter
    @Column(name = "name", nullable = false, length = 20)
    private String name;

    @Getter
    @Column(name = "total_page", nullable = false)
    private int totalPage;

    @Getter
    @Column(name = "invite_code", nullable = false, length = 20)
    private String inviteCode;

    @Getter
    @Column(name = "password", nullable = false, length = 4)
    private String password;

    @Column(name = "rooms_end", nullable = false)
    private boolean roomsEnd = false;

    @Getter
    @Column(name = "daily_goal_page", nullable = false)
    private int dailyGoalPage;

    private Room(
            Long bookId,
            Long userId,
            String name,
            int totalPage,
            String inviteCode,
            String password,
            int dailyGoalPage) {
        this.bookId = bookId;
        this.userId = userId;
        this.name = name;
        this.totalPage = totalPage;
        this.inviteCode = inviteCode;
        this.password = password;
        this.dailyGoalPage = dailyGoalPage;
    }

    private static final int FULL_PERCENT = 100;

    public static Room create(
            Long bookId,
            Long userId,
            String name,
            int totalPage,
            String inviteCode,
            String password,
            int dailyGoalPage) {
        return new Room(
                bookId,
                userId,
                name,
                totalPage,
                inviteCode,
                password,
                dailyGoalPage);
    }

    public boolean matchesPassword(String password) {
        return this.password.equals(password);
    }

    public boolean isOwner(Long userId) {
        return this.userId != null && this.userId.equals(userId);
    }

    public boolean isEnded() {
        return this.roomsEnd;
    }

    public void end() {
        this.roomsEnd = true;
    }

    public int calculateProgress(int currentPage) {
        return (int) Math.min(
                (long) currentPage * FULL_PERCENT / totalPage,
                FULL_PERCENT
        );
    }

    public int calculateRoomProgress(List<Integer> currentPages) {
        if (currentPages.isEmpty()) {
            return 0;
        }

        long totalCurrentPage = currentPages.stream()
                .mapToLong(Integer::longValue)
                .sum();

        return (int) Math.min(
                totalCurrentPage * FULL_PERCENT
                        / ((long) currentPages.size() * totalPage),
                FULL_PERCENT
        );
    }
}