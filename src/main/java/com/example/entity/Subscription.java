package com.example.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(
    name = "subscriptions",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = { "subscriber_id", "channel_id" })
    }
)
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "subscriber_id", nullable = false)
    private UUID subscriberId;

    @Column(name = "channel_id", nullable = false)
    private UUID channelId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Subscription() {
    }

    // Setters

    public void setSubscriberId(UUID subscriberId) {
        this.subscriberId = subscriberId;
    }

    public void setChannelId(UUID channelId) {
        this.channelId = channelId;
    }

    // Getters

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