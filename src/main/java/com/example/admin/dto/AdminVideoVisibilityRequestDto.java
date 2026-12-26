package com.example.admin.dto;

import com.example.entity.VideoVisibility;

import jakarta.validation.constraints.NotNull;

public class AdminVideoVisibilityRequestDto {

    @NotNull
    private VideoVisibility visibility;

    public AdminVideoVisibilityRequestDto() {
    }

    public AdminVideoVisibilityRequestDto(VideoVisibility visibility) {
        this.visibility = visibility;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(VideoVisibility visibility) {
        this.visibility = visibility;
    }
}
