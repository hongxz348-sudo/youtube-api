package com.example.admin.dto;

import java.time.Instant;
import java.util.UUID;

public class CategoryResponseDto {

    private final UUID id;
    private final String name;
    private final String description;
    private final Instant createdAt;
    private final Instant updatedAt;

    public CategoryResponseDto(
            UUID id,
            String name,
            String description,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
