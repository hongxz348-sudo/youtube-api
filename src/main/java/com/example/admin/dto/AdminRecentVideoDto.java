package com.example.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminRecentVideoDto(
        UUID id,
        String title,
        String thumbnailUrl,
        String videoUrl,
        long viewCount,
        String uploaderUsername,
        Instant createdAt) {
}
