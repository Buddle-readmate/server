package com.readmate.buddle.domain.room.dto.response;

import com.readmate.buddle.domain.user.entity.ProfileImage;
import java.time.LocalDate;

// 교환독서방 멤버별 독서 진도 정보
public record RoomMemberProgressResponse(
        Long userId,
        String nickname,
        ProfileImage profileImage,
        int currentPage,
        int progress,
        LocalDate lastRecordDate
) {
}