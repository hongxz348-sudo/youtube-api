package com.example.dto;

import java.time.Instant;
import java.util.UUID;

public class CommentResponseDto {

    private final UUID id;
    private final String content;
    private final UUID videoId;
    private final UUID userId;
    private final String username;
    private final UUID parentCommentId;
    private final long replyCount;
    private final Instant createdAt;

    public CommentResponseDto(
            UUID id,
            String content,
            UUID videoId,
            UUID userId,
            String username,
            UUID parentCommentId,
            long replyCount,
            Instant createdAt) {
        this.id = id;
        this.content = content;
        this.videoId = videoId;
        this.userId = userId;
        this.username = username;
        this.parentCommentId = parentCommentId;
        this.replyCount = replyCount;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public UUID getVideoId() {
        return videoId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public UUID getParentCommentId() {
        return parentCommentId;
    }

    public long getReplyCount() {
        return replyCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
