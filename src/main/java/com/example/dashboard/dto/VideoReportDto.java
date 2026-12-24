package com.example.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

public record VideoReportDto(
    UUID videoId,
    String title,
    Instant uploadDate,
    VideoVisibility visibility,
    VideoStatus status,
    long viewCount,
    long likeCount,
    long commentCount
) {
}
