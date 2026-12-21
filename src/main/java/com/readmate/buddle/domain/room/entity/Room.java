package com.readmate.buddle.domain.room.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Getter;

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

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "name", nullable = false, length = 20)
    private String name;

    @Column(name = "total_page", nullable = false)
    private int totalPage;

    @Column(name = "invite_code", nullable = false, length = 20)
    private String inviteCode;

    @Column(name = "password", nullable = false, length = 4)
    private String password;

    @Column(name = "rooms_end", nullable = false)
    private boolean roomsEnd = false;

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

    public boolean isOwner(Long userId) {
        return this.userId != null && this.userId.equals(userId);
    }

    public boolean isEnded() {
        return this.roomsEnd;
    }

    public void end() {
        this.roomsEnd = true;
    }
}