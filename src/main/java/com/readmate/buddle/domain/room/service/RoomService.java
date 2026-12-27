package com.readmate.buddle.domain.room.service;

import com.readmate.buddle.domain.room.dto.request.CreateRoomRequest;
import com.readmate.buddle.domain.room.dto.response.CreateRoomResponse;
import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.entity.RoomMember;
import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.domain.room.dto.response.RoomDetailResponse;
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
import com.readmate.buddle.domain.room.dto.response.RoomMemberProgressResponse;
import com.readmate.buddle.domain.user.entity.User;
import com.readmate.buddle.domain.user.repository.UserRepository;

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
    private final UserRepository userRepository;

    private static final String INVITE_CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int INVITE_CODE_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int MAX_ROOM_MEMBERS = 6;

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

    // 교환독서방 상세 정보 및 멤버별 독서 진도 조회
    @Transactional(readOnly = true)
    public RoomDetailResponse getRoomDetail(Long userId, Long roomId) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_NOT_FOUND));

        List<Long> userIds =
                roomMemberRepository.findUserIdsByRoomId(roomId);

        if (!userIds.contains(userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_NOT_MEMBER);
        }

        Book book = bookService.getBookById(room.getBookId());

        List<User> users = userRepository.findAllById(userIds);

        Map<Long, Integer> currentPages =
                shelfService.getCurrentPages(userIds, room.getBookId());

        List<RoomMemberProgressResponse> members = users.stream()
                .map(user -> toMemberProgressResponse(
                        user, room, currentPages))
                .toList();

        List<Integer> memberPages = userIds.stream()
                .map(memberId -> currentPages.getOrDefault(memberId, 0))
                .toList();

        int progress = room.calculateRoomProgress(memberPages);

        return new RoomDetailResponse(
                room.getId(),
                room.getName(),
                room.isOwner(userId),
                room.isEnded(),
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCoverImageUrl(),
                room.getTotalPage(),
                room.getDailyGoalPage(),
                userIds.size(),
                progress,
                members
        );
    }

    // 멤버 정보와 독서 진도를 응답 DTO로 변환
    private RoomMemberProgressResponse toMemberProgressResponse(
            User user,
            Room room,
            Map<Long, Integer> currentPages
    ) {
        Long userId = user.toUserId().value();

        int currentPage = currentPages.getOrDefault(userId, 0);
        int progress = room.calculateProgress(currentPage);

        return new RoomMemberProgressResponse(
                userId,
                user.getNickname(),
                user.getProfileImage(),
                currentPage,
                progress,
                null // TODO: Record 구현 이후 마지막 기록 날짜 연동
        );
    }
}