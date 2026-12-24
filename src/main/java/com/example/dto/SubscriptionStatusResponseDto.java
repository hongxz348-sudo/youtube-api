package com.example.dto;

public class SubscriptionStatusResponseDto {

    private final boolean subscribed;
    private final long subscriberCount;

    public SubscriptionStatusResponseDto(boolean subscribed, long subscriberCount) {
        this.subscribed = subscribed;
        this.subscriberCount = subscriberCount;
    }

    public boolean isSubscribed() {
        return subscribed;
    }

    public long getSubscriberCount() {
        return subscriberCount;
    }
}
