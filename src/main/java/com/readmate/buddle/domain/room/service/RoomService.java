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

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;

    private static final String INVITE_CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int INVITE_CODE_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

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
}