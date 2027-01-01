package com.readmate.buddle.domain.record.service;

import com.readmate.buddle.domain.comment.repository.CommentRepository;
import com.readmate.buddle.domain.record.dto.request.CreateRecordRequest;
import com.readmate.buddle.domain.record.dto.response.CreateRecordResponse;
import com.readmate.buddle.domain.record.dto.response.RecordListItemResponse;
import com.readmate.buddle.domain.record.dto.response.RecordListResponse;
import com.readmate.buddle.domain.record.entity.Record;
import com.readmate.buddle.domain.record.entity.RecordReaction;
import com.readmate.buddle.domain.record.exception.RecordErrorCode;
import com.readmate.buddle.domain.record.repository.RecordReactionRepository;
import com.readmate.buddle.domain.record.repository.RecordRepository;
import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.domain.room.repository.RoomMemberRepository;
import com.readmate.buddle.domain.room.repository.RoomRepository;
import com.readmate.buddle.domain.story.exception.StoryErrorCode;
import com.readmate.buddle.domain.story.repository.StoryRepository;
import com.readmate.buddle.domain.user.entity.User;
import com.readmate.buddle.domain.user.repository.UserRepository;
import com.readmate.buddle.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final RecordRepository recordRepository;
    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;
    private final RecordReactionRepository recordReactionRepository;
    private final CommentRepository commentRepository;

    // 이야기 기록 생성
    @Transactional
    public CreateRecordResponse createRecord(
            Long userId,
            Long roomId,
            Long storyId,
            CreateRecordRequest request
    ) {
        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new BusinessException(
                        RoomErrorCode.ROOM_NOT_FOUND));

        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_NOT_MEMBER);
        }

        if (room.isEnded()) {
            throw new BusinessException(RoomErrorCode.ROOM_ALREADY_ENDED);
        }

        storyRepository.findByIdAndRoomId(storyId, roomId)
                .orElseThrow(() -> new BusinessException(
                        StoryErrorCode.STORY_NOT_FOUND));

        if (recordRepository.existsByStoryIdAndUserId(storyId, userId)) {
            throw new BusinessException(RecordErrorCode.RECORD_ALREADY_EXISTS);
        }

        Record record = Record.create(
                storyId,
                userId,
                request.content()
        );

        recordRepository.save(record);

        return new CreateRecordResponse(record.getId());
    }

    // 이야기 기록 목록 조회
    @Transactional(readOnly = true)
    public RecordListResponse getRecordList(
            Long userId,
            Long roomId,
            Long storyId
    ) {
        roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_NOT_FOUND));

        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_NOT_MEMBER);
        }

        storyRepository.findByIdAndRoomId(storyId, roomId)
                .orElseThrow(() ->
                        new BusinessException(StoryErrorCode.STORY_NOT_FOUND));

        List<Record> records =
                recordRepository.findAllByStoryIdOrderByCreatedAtAscIdAsc(storyId);

        if (records.isEmpty()) {
            return new RecordListResponse(storyId, false, List.of());
        }

        List<Long> recordIds = records.stream()
                .map(Record::getId)
                .toList();

        List<Long> userIds = records.stream()
                .map(Record::getUserId)
                .distinct()
                .toList();

        Map<Long, User> userMap = userRepository.findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(
                        user -> user.toUserId().value(),
                        Function.identity()
                ));

        Map<Long, List<RecordReaction>> reactionMap =
                recordReactionRepository.findAllByRecordIdIn(recordIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                RecordReaction::getRecordId
                        ));

        Map<Long, Long> commentCountMap =
                commentRepository.countByRecordIds(recordIds)
                        .stream()
                        .collect(Collectors.toMap(
                                CommentRepository.RecordCommentCount::getRecordId,
                                CommentRepository.RecordCommentCount::getCommentCount
                        ));

        boolean hasMyRecord = records.stream()
                .anyMatch(record -> record.getUserId().equals(userId));

        List<RecordListItemResponse> responses = records.stream()
                .map(record -> {
                    User author = userMap.get(record.getUserId());

                    List<RecordReaction> reactions = reactionMap.getOrDefault(
                            record.getId(), List.of()
                    );

                    boolean hasMyReaction = reactions.stream()
                            .anyMatch(reaction ->
                                    reaction.getUserId().equals(userId));

                    return new RecordListItemResponse(
                            record.getId(),
                            record.getUserId(),
                            author != null ? author.getNickname() : null,
                            author != null ? author.getProfileImage() : null,
                            record.getContent(),
                            record.getUserId().equals(userId),
                            reactions.size(),
                            hasMyReaction,
                            commentCountMap.getOrDefault(record.getId(), 0L),
                            record.getCreatedAt(),
                            record.getUpdatedAt()
                    );
                })
                .toList();

        return new RecordListResponse(storyId, hasMyRecord, responses);
    }
}