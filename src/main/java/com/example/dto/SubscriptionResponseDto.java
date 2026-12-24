package com.example.dto;

import java.time.Instant;
import java.util.UUID;

public class SubscriptionResponseDto {

    private final UUID id;
    private final UUID subscriberId;
    private final UUID channelId;
    private final String channelUsername;
    private final String channelEmail;
    private final Instant createdAt;

    public SubscriptionResponseDto(
            UUID id,
            UUID subscriberId,
            UUID channelId,
            Instant createdAt) {
        this(id, subscriberId, channelId, null, null, createdAt);
    }

    public SubscriptionResponseDto(
            UUID id,
            UUID subscriberId,
            UUID channelId,
            String channelUsername,
            String channelEmail,
            Instant createdAt) {
        this.id = id;
        this.subscriberId = subscriberId;
        this.channelId = channelId;
        this.channelUsername = channelUsername;
        this.channelEmail = channelEmail;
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

    public String getChannelUsername() {
        return channelUsername;
    }

    public String getChannelEmail() {
        return channelEmail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
