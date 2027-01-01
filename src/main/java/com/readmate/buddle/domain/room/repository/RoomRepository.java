package com.readmate.buddle.domain.room.repository;

import com.readmate.buddle.domain.room.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByInviteCode(String inviteCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Room> findByInviteCode(String inviteCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :roomId")
    Optional<Room> findByIdForUpdate(@Param("roomId") Long roomId);

    @Query("""
            SELECT r
            FROM Room r
            WHERE r.id IN (
                SELECT rm.roomId
                FROM RoomMember rm
                WHERE rm.userId = :userId
            )
            ORDER BY r.createdAt DESC
            """)
    List<Room> findAllByMemberUserId(@Param("userId") Long userId);
}