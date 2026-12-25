package com.example.user.dto;

import java.util.List;

public record DashboardVideoActivityResponseDto(
    List<DashboardVideoActivityDto> likedVideos,
    List<DashboardVideoActivityDto> watchHistory
) {
}
