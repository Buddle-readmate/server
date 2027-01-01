package com.readmate.buddle.domain.record.entity;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "records_reactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_records_reactions_record_id_user_id",
                        columnNames = {"record_id", "user_id"}
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecordReaction extends BaseEntity {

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

    private RecordReaction(Long recordId, Long userId) {
        this.recordId = recordId;
        this.userId = userId;
    }

    public static RecordReaction create(Long recordId, Long userId) {
        return new RecordReaction(recordId, userId);
    }
}