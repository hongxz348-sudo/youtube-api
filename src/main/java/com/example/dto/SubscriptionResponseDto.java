package com.example.dto;

import java.time.Instant;
import java.util.UUID;

public class SubscriptionResponseDto {

    private final UUID id;
    private final UUID subscriberId;
    private final UUID channelId;
    private final Instant createdAt;

    public SubscriptionResponseDto(
            UUID id,
            UUID subscriberId,
            UUID channelId,
            Instant createdAt) {
        this.id = id;
        this.subscriberId = subscriberId;
        this.channelId = channelId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSubscriberId() {
        return subscriberId;
    }

    public UUID getChannelId() {
        return channelId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
