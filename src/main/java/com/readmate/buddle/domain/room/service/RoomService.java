package com.readmate.buddle.domain.room.service;

import com.readmate.buddle.domain.room.dto.request.CreateRoomRequest;
import com.readmate.buddle.domain.room.dto.response.CreateRoomResponse;
import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.entity.RoomMember;
import com.readmate.buddle.domain.room.repository.RoomRepository;
import com.readmate.buddle.domain.room.repository.RoomMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import com.readmate.buddle.domain.room.dto.response.RoomSettingsResponse;
import com.readmate.buddle.domain.room.dto.response.RoomMemberResponse;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.domain.user.repository.UserRepository;
import com.readmate.buddle.global.exception.BusinessException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;

    private static final String INVITE_CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int INVITE_CODE_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;

    @Transactional
    public CreateRoomResponse createRoom(
            Long userId,
            CreateRoomRequest request) {

        String inviteCode = generateInviteCode();

        Room room = Room.create(
                request.bookId(),
                userId,
                request.name(),
                request.totalPage(),
                inviteCode,
                request.password(),
                request.dailyGoalPage()
        );

        roomRepository.save(room);

        RoomMember roomMember = RoomMember.join(
                room.getId(),
                userId
        );

        roomMemberRepository.save(roomMember);

        return new CreateRoomResponse(
                room.getId(),
                inviteCode
        );
    }

    private String generateInviteCode() {
        String inviteCode;

        do {
            StringBuilder code = new StringBuilder();

            for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
                int index = RANDOM.nextInt(INVITE_CODE_CHARACTERS.length());
                code.append(INVITE_CODE_CHARACTERS.charAt(index));
            }

            inviteCode = code.toString();

        } while (roomRepository.existsByInviteCode(inviteCode));

        return inviteCode;
    }

    @Transactional(readOnly = true)
    public RoomSettingsResponse getRoomSettings(Long userId, Long roomId) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_NOT_FOUND));

        if (!room.isOwner(userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_ACCESS_DENIED);
        }

        if (room.isEnded()) {
            throw new BusinessException(RoomErrorCode.ROOM_ALREADY_ENDED);
        }

        List<Long> userIds =
                roomMemberRepository.findUserIdsByRoomId(roomId);

        List<RoomMemberResponse> members = userRepository.findAllById(userIds)
                .stream()
                .map(user -> new RoomMemberResponse(
                        user.toUserId().value(),
                        user.getNickname(),
                        user.getProfileImage(),
                        room.isOwner(user.toUserId().value())
                ))
                .toList();

        return new RoomSettingsResponse(
                room.getId(),
                room.getName(),
                room.getInviteCode(),
                room.getPassword(),
                members
        );
    }
}