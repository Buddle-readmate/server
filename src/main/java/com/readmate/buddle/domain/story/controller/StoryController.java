package com.readmate.buddle.domain.story.controller;

import com.readmate.buddle.domain.story.dto.request.CreateStoryRequest;
import com.readmate.buddle.domain.story.dto.response.CreateStoryResponse;
import com.readmate.buddle.domain.story.service.StoryService;
import com.readmate.buddle.global.security.resolver.LoginUser;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.domain.user.entity.UserId;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
}