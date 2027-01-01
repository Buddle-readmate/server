package com.readmate.buddle.domain.comment.repository;

import com.readmate.buddle.domain.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 생각별 댓글 수 일괄 조회
    @Query("""
            SELECT c.recordId AS recordId,
                   COUNT(c.id) AS commentCount
            FROM Comment c
            WHERE c.recordId IN :recordIds
            GROUP BY c.recordId
            """)
    List<RecordCommentCount> countByRecordIds(
            @Param("recordIds") List<Long> recordIds
    );

    interface RecordCommentCount {
        Long getRecordId();
        Long getCommentCount();
    }
}