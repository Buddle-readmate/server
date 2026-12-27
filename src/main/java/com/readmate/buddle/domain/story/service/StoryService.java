package com.readmate.buddle.domain.story.service;

import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.domain.room.repository.RoomMemberRepository;
import com.readmate.buddle.domain.room.repository.RoomRepository;
import com.readmate.buddle.domain.story.dto.request.CreateStoryRequest;
import com.readmate.buddle.domain.story.dto.response.CreateStoryResponse;
import com.readmate.buddle.domain.story.entity.Story;
import com.readmate.buddle.domain.story.exception.StoryErrorCode;
import com.readmate.buddle.domain.story.repository.StoryRepository;
import com.readmate.buddle.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StoryService {

    private final StoryRepository storyRepository;
    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;

    // 교환독서방 이야기 생성
    @Transactional
    public CreateStoryResponse createStory(
            Long userId,
            Long roomId,
            CreateStoryRequest request
    ) {
        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_NOT_FOUND));

        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_NOT_MEMBER);
        }

        if (room.isEnded()) {
            throw new BusinessException(RoomErrorCode.ROOM_ALREADY_ENDED);
        }

        if (request.page() > room.getTotalPage()) {
            throw new BusinessException(StoryErrorCode.STORY_INVALID_PAGE);
        }

        Story story = Story.create(
                roomId,
                userId,
                request.page(),
                request.quote(),
                request.question()
        );

        storyRepository.save(story);

        return new CreateStoryResponse(story.getId());
    }
}