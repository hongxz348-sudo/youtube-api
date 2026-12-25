
package com.example.dto;

import java.util.UUID;

import com.example.entity.VideoVisibility;

import jakarta.validation.constraints.NotNull;

public class VideoRequestDto{

    private String title;
    private String description;
    private VideoVisibility visibility;
    
    @NotNull
    private UUID categoryId;

    public VideoRequestDto() {
    }

    public VideoRequestDto(
            String title,
            String description,
            VideoVisibility visibility,
            UUID categoryId
    ) {
        this.title = title;
        this.description = description;
        this.visibility = visibility;
        this.categoryId = categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setVisibility(VideoVisibility visibility) {
        this.visibility = visibility;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }
}
