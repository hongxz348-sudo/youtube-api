package com.example.admin.dto;

import java.time.LocalDate;

public record AdminPlatformActivityDto(
        LocalDate date,
        long users,
        long uploads,
        long views) {
}
