package com.readmate.buddle.domain.room.exception;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
public enum RoomErrorCode implements ErrorCode {

    ROOM_NOT_FOUND(NOT_FOUND, "존재하지 않는 교환독서방입니다."),
    ROOM_INVALID_INVITE_CODE(NOT_FOUND, "존재하지 않는 초대코드입니다."),
    ROOM_INVALID_PASSWORD(FORBIDDEN, "비밀번호가 일치하지 않습니다."),
    ROOM_FULL(CONFLICT, "방의 최대 참여 인원을 초과했습니다."),
    ROOM_ALREADY_ENDED(CONFLICT, "종료된 교환독서방입니다."),
    ROOM_ALREADY_MEMBER(CONFLICT, "이미 참여 중인 교환독서방입니다."),
    ROOM_MEMBER_KICKED(FORBIDDEN, "추방된 교환독서방에는 다시 참여할 수 없습니다."),
    ROOM_BOOK_ACCESS_DENIED(FORBIDDEN, "해당 도서의 교환독서방에 참여할 수 없습니다."),
    ROOM_ACCESS_DENIED(FORBIDDEN, "방장만 접근할 수 있습니다."),
    ROOM_NOT_MEMBER(FORBIDDEN, "해당 교환독서방의 멤버가 아닙니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String message() {
        return message;
    }
}