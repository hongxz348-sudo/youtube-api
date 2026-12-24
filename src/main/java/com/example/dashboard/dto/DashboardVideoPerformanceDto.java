package com.example.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

public record DashboardVideoPerformanceDto(
    UUID videoId,
    String title,
    long viewCount,
    long likeCount,
    long commentCount,
    Instant createdAt
) {
}
