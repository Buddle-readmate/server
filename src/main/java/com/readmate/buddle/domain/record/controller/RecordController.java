package com.readmate.buddle.domain.record.controller;

import com.readmate.buddle.domain.record.dto.request.CreateRecordRequest;
import com.readmate.buddle.domain.record.dto.response.CreateRecordResponse;
import com.readmate.buddle.domain.record.service.RecordService;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.security.resolver.LoginUser;
import com.readmate.buddle.domain.record.dto.response.RecordListResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rooms/{roomId}/stories/{storyId}/records")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    @Operation(summary = "생각 작성")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CreateRecordResponse> createRecord(
            @LoginUser UserId userId,
            @PathVariable Long roomId,
            @PathVariable Long storyId,
            @RequestBody @Valid CreateRecordRequest request
    ) {
        CreateRecordResponse response = recordService.createRecord(
                userId.value(),
                roomId,
                storyId,
                request
        );

        return ApiResponse.success(HttpStatus.CREATED, response);
    }

    @Operation(summary = "생각 목록 조회")
    @GetMapping
    public ApiResponse<RecordListResponse> getRecordList(
            @LoginUser UserId userId,
            @PathVariable Long roomId,
            @PathVariable Long storyId
    ) {
        RecordListResponse response =
                recordService.getRecordList(userId.value(), roomId, storyId);

        return ApiResponse.success(HttpStatus.OK, response);
    }
}