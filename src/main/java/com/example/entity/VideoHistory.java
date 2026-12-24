package com.example.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "video_history",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "video_id"})
    })
public class VideoHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @Column(nullable = false)
    private Instant lastWatchedAt;

    public VideoHistory() {
    }

    @PrePersist
    @PreUpdate
    protected void updateWatchedAt() {
        lastWatchedAt = Instant.now();
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public void setVideo(Video video) {
        this.video = video;
    }

    public UUID getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public Video getVideo() {
        return video;
    }

    public Instant getLastWatchedAt() {
        return lastWatchedAt;
    }
}
