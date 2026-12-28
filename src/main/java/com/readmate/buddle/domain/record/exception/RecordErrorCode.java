package com.readmate.buddle.domain.record.exception;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.CONFLICT;

@RequiredArgsConstructor
public enum RecordErrorCode implements ErrorCode {

    RECORD_ALREADY_EXISTS(CONFLICT, "이미 해당 이야기에 생각을 작성했습니다.");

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