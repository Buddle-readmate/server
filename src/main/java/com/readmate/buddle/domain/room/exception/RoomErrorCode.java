package com.readmate.buddle.domain.room.exception;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.*;

@RequiredArgsConstructor
public enum RoomErrorCode implements ErrorCode {

    ROOM_NOT_FOUND(NOT_FOUND, "존재하지 않는 교환독서방입니다."),
    ROOM_ACCESS_DENIED(FORBIDDEN, "방장만 접근할 수 있습니다."),
    ROOM_ALREADY_ENDED(CONFLICT, "종료된 교환독서방입니다.");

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