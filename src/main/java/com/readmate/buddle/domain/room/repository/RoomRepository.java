package com.readmate.buddle.domain.room.repository;

import com.readmate.buddle.domain.room.entity.Room;
import jakarta.persistence.LockModeType;
import jakarta.persistence.LockModeType;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByInviteCode(String inviteCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Room> findByInviteCode(String inviteCode);

    // 방 ID로 비관적 쓰기 락을 적용하여 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :roomId")
    Optional<Room> findByIdForUpdate(@Param("roomId") Long roomId);
}