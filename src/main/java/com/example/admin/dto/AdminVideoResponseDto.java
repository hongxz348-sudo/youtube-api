package com.example.admin.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

public record AdminVideoResponseDto(
        UUID id,
        String title,
        String description,
        String thumbnailUrl,
        String videoUrl,
        VideoStatus status,
        VideoVisibility visibility,
        Instant createdAt,
        UUID uploaderId,
        String uploaderUsername,
        String uploaderEmail,
        Long durationSeconds,
        Long viewCount,
        UUID categoryId,
        String categoryName) {
}
