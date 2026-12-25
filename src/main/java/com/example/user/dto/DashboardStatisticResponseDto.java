package com.example.user.dto;

import java.util.List;

public record DashboardStatisticResponseDto(
    long totalVideos,
    long publicVideos,
    long privateVideos,
    long unlistedVideos,
    long totalViews,
    long totalLikes,
    long totalComments,
    long subscriberCount,
    List<DashboardVideoPerformanceDto> videoPerformance,
    List<DashboardVideoPerformanceDto> topVideos
) {
}
