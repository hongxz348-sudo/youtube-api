
package com.example.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

public class VideoResponse {

    private UUID id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private String videoUrl;
    private VideoStatus status;
    private VideoVisibility visibility;
    private Instant createdAt;
    private String uploaderName;
    private String uploaderProfileUrl;
    private Long durationSeconds;
    private Long viewCount;
    private UUID categoryId;
    private VideoCategoryResponseDto category;

    public VideoResponse(
            UUID id,
            String title,
            String description,
            String thumbnailUrl,
            String videoUrl,
            VideoStatus status,
            VideoVisibility visibility,
            Instant createdAt,
            String uploaderName,
            String uploaderProfileUrl,
            Long durationSeconds,
            Long viewCount,
            UUID categoryId,
            VideoCategoryResponseDto category
        ) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.videoUrl = videoUrl;
        this.status = status;
        this.visibility = visibility;
        this.createdAt = createdAt;
        this.uploaderName = uploaderName;
        this.uploaderProfileUrl = uploaderProfileUrl;
        this.durationSeconds = durationSeconds;
        this.viewCount = viewCount;
        this.categoryId = categoryId;
        this.category = category;
    }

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

    public String getUploaderName() {
        return uploaderName;
    }

    public VideoStatus getStatus() {
        return status;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    public String getUploaderProfileUrl() {
        return uploaderProfileUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public VideoCategoryResponseDto getCategory() {
        return category;
    }
}
