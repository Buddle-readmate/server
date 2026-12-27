package com.readmate.buddle.domain.story.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import com.readmate.buddle.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum StoryErrorCode implements ErrorCode {

    STORY_INVALID_PAGE(BAD_REQUEST, "이야기의 페이지 번호가 유효 범위를 벗어났습니다.");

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