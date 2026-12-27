package com.readmate.buddle.domain.story.exception;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
public enum StoryErrorCode implements ErrorCode {

    STORY_INVALID_PAGE(BAD_REQUEST, "이야기의 페이지 번호가 유효 범위를 벗어났습니다."),
    STORY_NOT_FOUND(NOT_FOUND, "존재하지 않는 이야기입니다."),
    STORY_ACCESS_DENIED(FORBIDDEN, "이야기를 생성한 사용자만 수정하거나 삭제할 수 있습니다."),
    STORY_HAS_RECORDS(CONFLICT, "기록이 존재하는 이야기는 수정하거나 삭제할 수 없습니다."),
    STORY_EMPTY_UPDATE(BAD_REQUEST, "수정할 내용이 없습니다.");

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