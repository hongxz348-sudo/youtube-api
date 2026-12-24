package com.example.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

public record DashboardVideoActivityDto(
    UUID videoId,
    String title,
    String thumbnailUrl,
    String videoUrl,
    UUID channelId,
    String channelName,
    String channelProfileUrl,
    Instant interactionAt
) {
}
