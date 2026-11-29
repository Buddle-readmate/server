package com.readmate.buddle.domain.room.repository;

import com.readmate.buddle.domain.room.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomMemberRepository extends JpaRepository<RoomMember, Long> {

}