package com.readmate.buddle.domain.comment.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "comments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Column(name = "record_id", nullable = false)
    @Getter
    private Long recordId;

    @Column(name = "user_id", nullable = false)
    @Getter
    private Long userId;

    @Column(nullable = false, length = 500)
    @Getter
    private String content;

    private Comment(Long recordId, Long userId, String content) {
        this.recordId = recordId;
        this.userId = userId;
        this.content = content;
    }

    public static Comment create(Long recordId, Long userId, String content) {
        return new Comment(recordId, userId, content);
    }
}