package com.example.user.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.dto.VideoCategoryResponseDto;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

public class DashboardVideoResponseDto {

    private UUID id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private String videoUrl;
    private VideoStatus status;
    private VideoVisibility visibility;
    private Long viewCount;
    private Instant createdAt;
    private UUID categoryId;
    private VideoCategoryResponseDto category;

    // Constructor
    public DashboardVideoResponseDto(
            UUID id,
            String title,
            String description,
            String thumbnailUrl,
            String videoUrl,
            VideoStatus status,
            VideoVisibility visibility,
            Long viewCount,
            Instant createdAt,
            UUID categoryId,
            VideoCategoryResponseDto category) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.videoUrl = videoUrl;
        this.status = status;
        this.visibility = visibility;
        this.viewCount = viewCount;
        this.createdAt = createdAt;
        this.categoryId = categoryId;
        this.category = category;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public VideoStatus getStatus() {
        return status;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public VideoCategoryResponseDto getCategory() {
        return category;
    }
}