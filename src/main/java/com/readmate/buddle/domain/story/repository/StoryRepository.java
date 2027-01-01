package com.readmate.buddle.domain.story.repository;

import com.readmate.buddle.domain.story.entity.Story;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoryRepository extends JpaRepository<Story, Long> {

    // 방의 이야기 목록을 페이지 오름차순으로 조회
    List<Story> findAllByRoomIdOrderByPageAscIdAsc(Long roomId);

    // 방의 이야기 목록을 페이지 내림차순으로 조회
    List<Story> findAllByRoomIdOrderByPageDescIdAsc(Long roomId);
}