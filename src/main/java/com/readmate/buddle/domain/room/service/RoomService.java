package com.readmate.buddle.domain.room.service;

import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.book.service.BookService;
import com.readmate.buddle.domain.room.dto.request.CreateRoomRequest;
import com.readmate.buddle.domain.room.dto.request.JoinRoomRequest;
import com.readmate.buddle.domain.room.dto.response.CreateRoomResponse;
import com.readmate.buddle.domain.room.dto.response.JoinRoomResponse;
import com.readmate.buddle.domain.room.dto.response.RoomDetailResponse;
import com.readmate.buddle.domain.room.dto.response.RoomEndResponse;
import com.readmate.buddle.domain.room.dto.response.RoomListItemResponse;
import com.readmate.buddle.domain.room.dto.response.RoomListResponse;
import com.readmate.buddle.domain.room.dto.response.RoomMemberProgressResponse;
import com.readmate.buddle.domain.room.dto.response.RoomMemberResponse;
import com.readmate.buddle.domain.room.dto.response.RoomSettingsResponse;
import com.readmate.buddle.domain.room.entity.Room;
import com.readmate.buddle.domain.room.entity.RoomMember;
import com.readmate.buddle.domain.room.exception.RoomErrorCode;
import com.readmate.buddle.domain.room.repository.RoomMemberRepository;
import com.readmate.buddle.domain.room.repository.RoomRepository;
import com.readmate.buddle.domain.shelf.service.ShelfService;
import com.readmate.buddle.domain.user.entity.User;
import com.readmate.buddle.domain.user.repository.UserRepository;
import com.readmate.buddle.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private static final String INVITE_CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int INVITE_CODE_LENGTH = 6;
    private static final int MAX_ROOM_MEMBERS = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final ShelfService shelfService;
    private final BookService bookService;
    private final UserRepository userRepository;

    // 교환독서방 생성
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

    // 교환독서방 참여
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

    // 교환독서방 설정 조회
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

    // 교환독서방 종료
    @Transactional
    public RoomEndResponse endRoom(Long userId, Long roomId) {

        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() ->
                        new BusinessException(RoomErrorCode.ROOM_NOT_FOUND));

        if (!room.isOwner(userId)) {
            throw new BusinessException(RoomErrorCode.ROOM_ACCESS_DENIED);
        }

        if (room.isEnded()) {
            throw new BusinessException(RoomErrorCode.ROOM_ALREADY_ENDED);
        }

        room.end();

        return new RoomEndResponse(
                room.getId(),
                room.isEnded()
        );
    }

    // 사용자가 참여한 전체 교환독서방 목록 조회
    @Transactional(readOnly = true)
    public RoomListResponse getRoomList(Long userId) {

        List<Room> rooms = roomRepository.findAllByMemberUserId(userId);

        if (rooms.isEmpty()) {
            return new RoomListResponse(List.of());
        }

        List<Long> roomIds = rooms.stream()
                .map(Room::getId)
                .toList();

        List<Long> bookIds = rooms.stream()
                .map(Room::getBookId)
                .distinct()
                .toList();

        List<RoomMember> roomMembers =
                roomMemberRepository.findAllByRoomIdIn(roomIds);

        Map<Long, List<RoomMember>> membersByRoomId =
                roomMembers.stream()
                        .collect(Collectors.groupingBy(RoomMember::getRoomId));

        Map<Long, Book> booksById =
                bookService.getBooksByIds(bookIds);

        List<Long> userIds = roomMembers.stream()
                .map(RoomMember::getUserId)
                .distinct()
                .toList();

        Map<Long, Map<Long, Integer>> currentPagesByBooks =
                shelfService.getCurrentPagesByBooks(userIds, bookIds);

        List<RoomListItemResponse> roomItems = rooms.stream()
                .filter(room -> booksById.containsKey(room.getBookId()))
                .map(room -> toRoomListItemResponse(
                        room,
                        membersByRoomId,
                        booksById,
                        currentPagesByBooks
                ))
                .toList();

        return new RoomListResponse(roomItems);
    }

    // 중복되지 않는 초대코드 생성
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

    // 교환독서방 전체 진행률 계산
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

        // 실제 존재하는 멤버의 사용자 ID 추출
        List<Long> validUserIds = users.stream()
                .map(user -> user.toUserId().value())
                .toList();

        Map<Long, Integer> currentPages =
                shelfService.getCurrentPages(validUserIds, room.getBookId());

        List<RoomMemberProgressResponse> members = users.stream()
                .map(user -> toMemberProgressResponse(
                        user, room, currentPages))
                .toList();

        List<Integer> memberPages = validUserIds.stream()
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
                validUserIds.size(),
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

    // 방 정보와 멤버별 독서 진도를 목록 응답 DTO로 변환
    private RoomListItemResponse toRoomListItemResponse(
            Room room,
            Map<Long, List<RoomMember>> membersByRoomId,
            Map<Long, Book> booksById,
            Map<Long, Map<Long, Integer>> currentPagesByBooks
    ) {
        List<RoomMember> members =
                membersByRoomId.getOrDefault(room.getId(), List.of());

        Book book = booksById.get(room.getBookId());

        Map<Long, Integer> currentPages =
                currentPagesByBooks.getOrDefault(room.getBookId(), Map.of());

        List<Integer> memberPages = members.stream()
                .map(member -> currentPages.getOrDefault(member.getUserId(), 0))
                .toList();

        int progress = room.calculateRoomProgress(memberPages);

        return new RoomListItemResponse(
                room.getId(),
                room.getName(),
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCoverImageUrl(),
                room.getTotalPage(),
                members.size(),
                progress,
                room.isEnded()
        );
    }
}