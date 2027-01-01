package com.readmate.buddle.domain.record.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_records_story_id_user_id",
                        columnNames = {"story_id", "user_id"}
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Record extends BaseEntity {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Column(name = "story_id", nullable = false)
    private Long storyId;

    @Getter
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Getter
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    private Record(Long storyId, Long userId, String content) {
        this.storyId = storyId;
        this.userId = userId;
        this.content = content;
    }

    public static Record create(Long storyId, Long userId, String content) {
        return new Record(storyId, userId, content);
    }
}