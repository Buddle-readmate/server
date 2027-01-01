package com.readmate.buddle.domain.room.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Getter;

@Entity
@Table(
        name = "room_members",
        uniqueConstraints =
        @UniqueConstraint(
                name = "uk_room_members_room_id_user_id",
                columnNames = {"room_id", "user_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoomMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Getter
    @Column(name = "user_id", nullable = false)
    private Long userId;

    private RoomMember(Long roomId, Long userId) {
        this.roomId = roomId;
        this.userId = userId;
    }

    public static RoomMember join(Long roomId, Long userId) {
        return new RoomMember(roomId, userId);
    }
}