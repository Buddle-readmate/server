package com.readmate.buddle.domain.story.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "story")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Story extends BaseEntity {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Getter
    @Column(name = "page", nullable = false)
    private int page;

    @Getter
    @Column(name = "quote", nullable = false, length = 300)
    private String quote;

    @Getter
    @Column(name = "question", nullable = false, length = 200)
    private String question;

    private Story(
            Long roomId,
            Long userId,
            int page,
            String quote,
            String question
    ) {
        this.roomId = roomId;
        this.userId = userId;
        this.page = page;
        this.quote = quote;
        this.question = question;
    }

    public static Story create(
            Long roomId,
            Long userId,
            int page,
            String quote,
            String question
    ) {
        return new Story(roomId, userId, page, quote, question);
    }

    public boolean isCreatedBy(Long userId) {
        return this.userId.equals(userId);
    }

    public void update(Integer page, String question) {
        if (page != null) {
            this.page = page;
        }

        if (question != null) {
            this.question = question;
        }
    }
}