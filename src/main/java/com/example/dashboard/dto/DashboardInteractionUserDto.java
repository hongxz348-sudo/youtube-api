package com.example.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

public record DashboardInteractionUserDto(
    UUID userId,
    String username,
    String profileUrl,
    UUID videoId,
    String videoTitle,
    String comment,
    Instant createdAt
) {
}
