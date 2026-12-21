package com.example.dashboard.dto;

public record DashboardStatisticResponseDto(
    long totalVideos,
    long publicVideos,
    long privateVideos,
    long unlistedVideos
) {  
}
