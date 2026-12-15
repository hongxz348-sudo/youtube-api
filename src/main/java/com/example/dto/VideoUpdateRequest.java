package com.example.dto;

import com.example.entity.VideoVisibility;

public class VideoUpdateRequest {

    private String title;
    private String description;
    private VideoVisibility visibility;

    // Getters
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setVisibility(VideoVisibility visibility) {
        this.visibility = visibility;
    }
}