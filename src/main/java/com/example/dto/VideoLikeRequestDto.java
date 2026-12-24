package com.example.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public class VideoLikeRequestDto {

    @NotNull
    private UUID videoId;

    public UUID getVideoId() {
        return videoId;
    }

    public void setVideoId(UUID videoId) {
        this.videoId = videoId;
    }
}
