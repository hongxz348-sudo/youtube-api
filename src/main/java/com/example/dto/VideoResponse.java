
package com.example.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

public class VideoResponse {

    private UUID id;
    private String title;
    private String description;
    private VideoStatus status;
    private VideoVisibility visibility;
    private Instant createdAt;

    public VideoResponse(
            UUID id,
            String title,
            String description,
            VideoStatus status,
            VideoVisibility visibility,
            Instant createdAt) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.visibility = visibility;
        this.createdAt = createdAt;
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

    public VideoStatus getStatus() {
        return status;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
