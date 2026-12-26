package com.example.admin.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.entity.UserRole;

public record AdminUserResponseDto(
        UUID id,
        String username,
        String email,
        String profileUrl,
        UserRole role,
        Instant createdAt) {
}
