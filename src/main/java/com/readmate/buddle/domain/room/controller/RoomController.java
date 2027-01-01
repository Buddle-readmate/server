package com.readmate.buddle.domain.room.controller;

import com.readmate.buddle.domain.room.dto.request.CreateRoomRequest;
import com.readmate.buddle.domain.room.dto.response.CreateRoomResponse;
import com.readmate.buddle.domain.room.service.RoomService;
import com.readmate.buddle.global.response.ApiResponse;
import com.readmate.buddle.global.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.readmate.buddle.domain.user.entity.UserId;
import com.readmate.buddle.global.security.resolver.LoginUser;
import com.readmate.buddle.domain.room.dto.request.JoinRoomRequest;
import com.readmate.buddle.domain.room.dto.response.JoinRoomResponse;
import com.readmate.buddle.domain.room.dto.response.RoomSettingsResponse;
import com.readmate.buddle.domain.room.dto.response.RoomEndResponse;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.readmate.buddle.domain.room.dto.response.RoomListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import com.readmate.buddle.domain.room.dto.response.RoomDetailResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
@Tag(name = "교환독서방", description = "교환독서방 관련 API")
public class RoomController {

    private final RoomService roomService;

    @Operation(summary = "교환독서방 생성", description = "새로운 교환독서방을 생성합니다.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CreateRoomResponse> createRoom(
            @LoginUser UserId userId,
            @RequestBody @Valid CreateRoomRequest request
    ) {
        CreateRoomResponse response =
                roomService.createRoom(userId.value(), request);

        return ApiResponse.success(HttpStatus.CREATED, response);
    }

    @Operation(
            summary = "교환독서방 참여",
            description = "초대코드와 비밀번호를 통해 교환독서방에 참여합니다."
    )
    @PostMapping("/join")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<JoinRoomResponse> joinRoom(
            @LoginUser UserId userId,
            @RequestBody @Valid JoinRoomRequest request
    ) {
        JoinRoomResponse response =
                roomService.joinRoom(userId.value(), request);

        return ApiResponse.success(HttpStatus.CREATED, response);
    }

    @Operation(summary = "교환독서방 설정 조회")
    @GetMapping("/{roomId}/settings")
    public ApiResponse<RoomSettingsResponse> getRoomSettings(
            @LoginUser UserId userId,
            @PathVariable Long roomId) {

        RoomSettingsResponse response =
                roomService.getRoomSettings(userId.value(), roomId);

        return ApiResponse.success(HttpStatus.OK, response);
    }

    @Operation(summary = "교환독서방 종료")
    @PatchMapping("/{roomId}/end")
    public ApiResponse<RoomEndResponse> endRoom(
            @LoginUser UserId userId,
            @PathVariable Long roomId) {

        RoomEndResponse response =
                roomService.endRoom(userId.value(), roomId);

        return ApiResponse.success(HttpStatus.OK, response);
    }

    @Operation(summary = "교환독서방 목록 조회")
    @GetMapping
    public ApiResponse<RoomListResponse> getRoomList(
            @LoginUser UserId userId
    ) {
        RoomListResponse response =
                roomService.getRoomList(userId.value());

        return ApiResponse.success(HttpStatus.OK, response);
    }

    @Operation(summary = "교환독서방 상세 조회")
    @GetMapping("/{roomId}")
    public ApiResponse<RoomDetailResponse> getRoomDetail(
            @LoginUser UserId userId,
            @PathVariable Long roomId
    ) {
        RoomDetailResponse response =
                roomService.getRoomDetail(userId.value(), roomId);

        return ApiResponse.success(HttpStatus.OK, response);
    }
}