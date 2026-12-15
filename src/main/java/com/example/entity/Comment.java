
package com.example.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 2000)
    private String content;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser user;


    @ManyToOne
    @JoinColumn(name = "video_id")
    private Video video;

    
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Comment() {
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

    public void setContent(String content) {
        this.content = content;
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

    public String getContent() {
        return content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
