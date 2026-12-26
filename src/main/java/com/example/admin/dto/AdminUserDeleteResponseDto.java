package com.example.admin.dto;

import java.util.UUID;

public record AdminUserDeleteResponseDto(
        UUID id,
        String message) {
}
