package com.example.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public class SubscriptionRequestDto {

    @NotNull
    private UUID channelId;

    public UUID getChannelId() {
        return channelId;
    }

    public void setChannelId(UUID channelId) {
        this.channelId = channelId;
    }
}
