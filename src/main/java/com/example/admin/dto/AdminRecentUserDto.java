package com.example.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminRecentUserDto(
        UUID id,
        String username,
        String email,
        String profileUrl,
        Instant createdAt) {
}
