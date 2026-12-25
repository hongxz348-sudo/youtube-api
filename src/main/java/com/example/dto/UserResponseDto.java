package com.example.dto;

import java.util.UUID;

import com.example.entity.UserRole;

public class UserResponseDto {

    private UUID id;
    private String username;
    private String email;
    private String profileUrl;
    private UserRole role;

    public UserResponseDto(UUID id, String username, String email,String profileUrl,UserRole role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.profileUrl = profileUrl;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }
    
    public UserRole getRole(){
        return role;
    }

    public String getUsername() {
        return username;
    }

    public String getProfileUrl() {
        return profileUrl;
    }

    public String getEmail() {
        return email;
    }
}