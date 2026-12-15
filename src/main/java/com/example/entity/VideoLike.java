
package com.example.entity;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;

@Entity
@Table(
    name = "video_likes",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"user_id", "video_id"}
        )
    }
)
public class VideoLike {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public VideoLike() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    // Setters
    public void setUser(AppUser user) {
        this.user = user;
    }

    public void setVideo(Video video) {
        this.video = video;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public Video getVideo() {
        return video;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
