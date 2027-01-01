package com.readmate.buddle.domain.record.repository;

import com.readmate.buddle.domain.record.entity.RecordReaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecordReactionRepository
        extends JpaRepository<RecordReaction, Long> {

    // 생각별 공감 정보 일괄 조회
    List<RecordReaction> findAllByRecordIdIn(List<Long> recordIds);
}