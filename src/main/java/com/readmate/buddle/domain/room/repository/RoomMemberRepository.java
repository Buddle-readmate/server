package com.readmate.buddle.domain.room.repository;

import com.readmate.buddle.domain.room.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoomMemberRepository extends JpaRepository<RoomMember, Long> {

    boolean existsByRoomIdAndUserId(Long roomId, Long userId);

    long countByRoomId(Long roomId);

    @Query("""
            SELECT rm.userId
            FROM RoomMember rm
            WHERE rm.roomId = :roomId
            """)
    List<Long> findUserIdsByRoomId(@Param("roomId") Long roomId);

    // 여러 방의 멤버 일괄 조회
    List<RoomMember> findAllByRoomIdIn(List<Long> roomIds);
}