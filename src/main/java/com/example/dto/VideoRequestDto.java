
package com.example.dto;

import com.example.entity.VideoVisibility;

public class VideoRequestDto{

    private String title;
    private String description;
    private VideoVisibility visibility;

    public VideoRequestDto() {
    }

    public VideoRequestDto(
            String title,
            String description,
            VideoVisibility visibility
    ) {
        this.title = title;
        this.description = description;
        this.visibility = visibility;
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
