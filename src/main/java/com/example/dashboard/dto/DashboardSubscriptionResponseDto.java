package com.example.dashboard.dto;

import java.time.Instant;
import java.util.UUID;

public record DashboardSubscriptionResponseDto(
    UUID id,
    UUID subscriberId,
    String subscriberUsername,
    String subscriberEmail,
    String subscriberProfileUrl,
    Instant createdAt
) {
}
