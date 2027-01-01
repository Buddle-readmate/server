package com.readmate.buddle.domain.story.controller;

import com.readmate.buddle.domain.story.dto.request.CreateStoryRequest;
import com.readmate.buddle.domain.story.dto.request.StorySort;
import com.readmate.buddle.domain.story.dto.response.StoryListResponse;
import com.readmate.buddle.domain.story.dto.response.CreateStoryResponse;
import com.readmate.buddle.domain.story.dto.request.UpdateStoryRequest;
import com.readmate.buddle.domain.story.dto.response.UpdateStoryResponse;
import com.readmate.buddle.domain.story.service.StoryService;
import com.readmate.buddle.global.security.resolver.LoginUser;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.domain.user.entity.UserId;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/rooms/{roomId}/stories")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;

    @Operation(summary = "이야기 생성")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CreateStoryResponse> createStory(
            @LoginUser UserId userId,
            @PathVariable Long roomId,
            @RequestBody @Valid CreateStoryRequest request
    ) {
        CreateStoryResponse response =
                storyService.createStory(userId.value(), roomId, request);

        return ApiResponse.success(HttpStatus.CREATED, response);
    }

    @Operation(summary = "이야기 목록 조회")
    @GetMapping
    public ApiResponse<StoryListResponse> getStoryList(
            @LoginUser UserId userId,
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "ASC") StorySort sort
    ) {
        StoryListResponse response =
                storyService.getStoryList(userId.value(), roomId, sort);

        return ApiResponse.success(HttpStatus.OK, response);
    }

    @Operation(summary = "이야기 수정")
    @PatchMapping("/{storyId}")
    public ApiResponse<UpdateStoryResponse> updateStory(
            @LoginUser UserId userId,
            @PathVariable Long roomId,
            @PathVariable Long storyId,
            @RequestBody @Valid UpdateStoryRequest request
    ) {
        UpdateStoryResponse response = storyService.updateStory(
                userId.value(),
                roomId,
                storyId,
                request
        );

        return ApiResponse.success(HttpStatus.OK, response);
    }

    @Operation(summary = "이야기 삭제")
    @DeleteMapping("/{storyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStory(
            @LoginUser UserId userId,
            @PathVariable Long roomId,
            @PathVariable Long storyId
    ) {
        storyService.deleteStory(
                userId.value(),
                roomId,
                storyId
        );
    }
}