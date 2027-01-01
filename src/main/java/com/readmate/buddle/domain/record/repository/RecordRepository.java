package com.readmate.buddle.domain.record.repository;

import com.readmate.buddle.domain.record.entity.Record;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecordRepository extends JpaRepository<Record, Long> {

    // 이야기별 기록 작성자 및 작성 기록 수 일괄 조회
    @Query("""
            SELECT r.storyId AS storyId,
                   r.userId AS userId,
                   COUNT(r.id) AS recordCount
            FROM Record r
            WHERE r.storyId IN :storyIds
            GROUP BY r.storyId, r.userId
            ORDER BY r.storyId ASC, r.userId ASC
            """)
    List<StoryRecordSummary> findRecordSummariesByStoryIds(
            @Param("storyIds") List<Long> storyIds
    );

    interface StoryRecordSummary {

        Long getStoryId();

        Long getUserId();

        Long getRecordCount();
    }

    // 이야기의 기록 존재 여부 확인
    boolean existsByStoryId(Long storyId);

    // 해당 이야기에 사용자가 작성한 기록 존재 여부 확인
    boolean existsByStoryIdAndUserId(Long storyId, Long userId);

    // 해당 이야기의 기록 목록 조회
    List<Record> findAllByStoryIdOrderByCreatedAtAscIdAsc(Long storyId);
}