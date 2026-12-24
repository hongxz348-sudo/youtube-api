package com.example.dashboard.dto;

import java.util.List;

public record DashboardVideoActivityResponseDto(
    List<DashboardVideoActivityDto> likedVideos,
    List<DashboardVideoActivityDto> watchHistory
) {
}
