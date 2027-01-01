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
import com.readmate.buddle.domain.room.dto.request.JoinRoomRequest;
import com.readmate.buddle.domain.room.dto.response.JoinRoomResponse;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.global.exception.BusinessException;
import com.readmate.buddle.domain.shelf.service.ShelfService;
import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.domain.book.entity.Book;

import java.util.Locale;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final ShelfService shelfService;
    private final BookService bookService;

    private static final String INVITE_CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int INVITE_CODE_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int MAX_ROOM_MEMBERS = 6;

    @Transactional
    public CreateRoomResponse createRoom(
            Long userId,
            CreateRoomRequest request) {

        // 방 생성자의 도서 선택 권한 검증
        bookService.getSelectableBook(userId, request.bookId());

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

    @Transactional
    public JoinRoomResponse joinRoom(
            Long userId,
            JoinRoomRequest request) {

        String inviteCode = request.inviteCode()
                .toUpperCase(Locale.ROOT);

        Room room = roomRepository.findByInviteCode(inviteCode)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_INVALID_INVITE_CODE));

        if (!room.matchesPassword(request.password())) {
            throw new BusinessException(
                    RoomErrorCode.ROOM_INVALID_PASSWORD);
        }

        if (room.isEnded()) {
            throw new BusinessException(
                    RoomErrorCode.ROOM_ALREADY_ENDED);
        }

        Long roomId = room.getId();

        if (roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BusinessException(
                    RoomErrorCode.ROOM_ALREADY_MEMBER);
        }

        if (roomMemberRepository.countByRoomId(roomId) >= MAX_ROOM_MEMBERS) {
            throw new BusinessException(
                    RoomErrorCode.ROOM_FULL);
        }

        // 방 생성자의 직접 등록 도서 공유 권한 검증
        Book book = bookService.getBookById(room.getBookId());

        if (book.isCustom()
                && book.getRegisteredUserId() != null
                && !book.getRegisteredUserId().equals(room.getUserId())) {
            throw new BusinessException(
                    RoomErrorCode.ROOM_BOOK_ACCESS_DENIED);
        }

        RoomMember roomMember = RoomMember.join(roomId, userId);
        roomMemberRepository.save(roomMember);

        shelfService.addBookIfAbsent(
                userId,
                room.getBookId(),
                room.getTotalPage()
        );

        return new JoinRoomResponse(roomId);
    }

    private int getRoomProgress(Room room) {
        List<Long> userIds =
                roomMemberRepository.findUserIdsByRoomId(room.getId());

        Map<Long, Integer> currentPages =
                shelfService.getCurrentPages(userIds, room.getBookId());

        List<Integer> memberPages = userIds.stream()
                .map(userId -> currentPages.getOrDefault(userId, 0))
                .toList();

        return room.calculateRoomProgress(memberPages);
    }
}