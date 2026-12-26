package com.example.admin.dto;

import java.util.List;

public record AdminOverviewResponseDto(
        long totalUsers,
        long totalVideos,
        long totalViews,
        long comments,
        long totalLikes,
        List<AdminPlatformActivityDto> platformActivity,
        List<AdminRecentUserDto> recentUsers,
        List<AdminRecentVideoDto> recentVideos) {
}
