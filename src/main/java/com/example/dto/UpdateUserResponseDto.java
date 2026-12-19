package com.example.dto;

import java.util.UUID;

public class UpdateUserResponseDto {
    private UUID id;
    private String username;
    private String email;
    private String profileUrl;

    public UpdateUserResponseDto(UUID id, String username, String email,String profileUrl) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.profileUrl = profileUrl;
    }

    public UUID getId() {
        return id;
    }

    public String getProfileUrl() {
        return profileUrl;
    }
    public String getUsername() {
        return username;
    }
    public String getEmail() {
        return email;
    }
}
