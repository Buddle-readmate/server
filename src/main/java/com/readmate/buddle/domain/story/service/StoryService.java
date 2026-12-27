package com.readmate.buddle.domain.story.service;

import com.readmate.buddle.domain.record.repository.RecordRepository;
import com.readmate.buddle.domain.record.repository.RecordRepository.StoryRecordSummary;
import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.domain.room.repository.RoomMemberRepository;
import com.readmate.buddle.domain.room.repository.RoomRepository;
import com.readmate.buddle.domain.story.dto.request.CreateStoryRequest;
import com.readmate.buddle.domain.story.dto.request.StorySort;
import com.readmate.buddle.domain.story.dto.response.CreateStoryResponse;
import com.readmate.buddle.domain.story.dto.response.StoryListItemResponse;
import com.readmate.buddle.domain.story.dto.response.StoryListResponse;
import com.readmate.buddle.domain.story.dto.response.StoryParticipantResponse;
import com.readmate.buddle.domain.story.entity.Story;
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
public class StoryService {

    private final StoryRepository storyRepository;
    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;

    private final RecordRepository recordRepository;
    private final UserRepository userRepository;

    private static final int MAX_DISPLAY_PARTICIPANTS = 2;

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

    // 교환독서방 이야기 목록 조회
    @Transactional(readOnly = true)
    public StoryListResponse getStoryList(
            Long userId,
            Long roomId,
            StorySort sort
    ) {
        roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_NOT_FOUND));

        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_NOT_MEMBER);
        }

        List<Story> stories = switch (sort) {
            case ASC ->
                    storyRepository.findAllByRoomIdOrderByPageAscIdAsc(roomId);
            case DESC ->
                    storyRepository.findAllByRoomIdOrderByPageDescIdAsc(roomId);
        };

        if (stories.isEmpty()) {
            return new StoryListResponse(List.of());
        }

        List<Long> storyIds = stories.stream()
                .map(Story::getId)
                .toList();

        List<StoryRecordSummary> summaries =
                recordRepository.findRecordSummariesByStoryIds(storyIds);

        Map<Long, List<StoryRecordSummary>> summariesByStory =
                summaries.stream()
                        .collect(Collectors.groupingBy(
                                StoryRecordSummary::getStoryId
                        ));

        List<Long> participantIds = summariesByStory.values().stream()
                .flatMap(group -> group.stream()
                        .limit(MAX_DISPLAY_PARTICIPANTS))
                .map(StoryRecordSummary::getUserId)
                .distinct()
                .toList();

        Map<Long, User> usersById = participantIds.isEmpty()
                ? Map.of()
                : userRepository.findAllById(participantIds).stream()
                .collect(Collectors.toMap(
                        user -> user.toUserId().value(),
                        Function.identity()
                ));

        List<StoryListItemResponse> responses = stories.stream()
                .map(story -> toStoryListItemResponse(
                        story,
                        userId,
                        summariesByStory.getOrDefault(
                                story.getId(), List.of()
                        ),
                        usersById
                ))
                .toList();

        return new StoryListResponse(responses);
    }

    // 이야기별 기록 집계 및 작성자 정보를 응답 DTO로 변환
    private StoryListItemResponse toStoryListItemResponse(
            Story story,
            Long userId,
            List<StoryRecordSummary> summaries,
            Map<Long, User> usersById
    ) {
        long recordCount = summaries.stream()
                .mapToLong(StoryRecordSummary::getRecordCount)
                .sum();

        boolean hasMyRecord = summaries.stream()
                .anyMatch(summary ->
                        summary.getUserId().equals(userId));

        int participantCount = summaries.size();

        List<StoryParticipantResponse> participants = summaries.stream()
                .limit(MAX_DISPLAY_PARTICIPANTS)
                .map(summary -> {
                    Long participantId = summary.getUserId();
                    User user = usersById.get(participantId);

                    return new StoryParticipantResponse(
                            participantId,
                            user == null ? null : user.getNickname(),
                            user == null ? null : user.getProfileImage()
                    );
                })
                .toList();

        return new StoryListItemResponse(
                story.getId(),
                story.getPage(),
                story.getQuote(),
                story.getQuestion(),
                recordCount,
                hasMyRecord,
                participantCount,
                participants
        );
    }
}