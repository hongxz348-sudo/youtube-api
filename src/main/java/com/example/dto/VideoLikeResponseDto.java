package com.example.dto;

import java.time.Instant;
import java.util.UUID;

public class VideoLikeResponseDto {

    private final UUID id;
    private final UUID userId;
    private final UUID videoId;
    private final Instant createdAt;

    public VideoLikeResponseDto(
            UUID id,
            UUID userId,
            UUID videoId,
            Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.videoId = videoId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getVideoId() {
        return videoId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
