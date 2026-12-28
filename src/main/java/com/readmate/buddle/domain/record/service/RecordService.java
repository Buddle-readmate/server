package com.readmate.buddle.domain.record.service;

import com.readmate.buddle.domain.record.dto.request.CreateRecordRequest;
import com.readmate.buddle.domain.record.dto.response.CreateRecordResponse;
import com.readmate.buddle.domain.record.entity.Record;
import com.readmate.buddle.domain.record.exception.RecordErrorCode;
import com.readmate.buddle.domain.record.repository.RecordRepository;
import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.domain.room.repository.RoomMemberRepository;
import com.readmate.buddle.domain.room.repository.RoomRepository;
import com.readmate.buddle.domain.story.exception.StoryErrorCode;
import com.readmate.buddle.domain.story.repository.StoryRepository;
import com.readmate.buddle.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final RecordRepository recordRepository;
    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final StoryRepository storyRepository;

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
}