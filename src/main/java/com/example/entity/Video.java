package com.example.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "videos")
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000,nullable = true)
    private String description ;

    @Column(length = 255)
    private String storageKey;

    private String thumbnailKey;

    private Long fileSizeBytes;

    private Long durationSeconds;

    @Column(nullable = true)
    private Long viewCount = 0L;

    @Column(length = 100)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VideoStatus status = VideoStatus.PROCESSING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VideoVisibility visibility = VideoVisibility.PUBLIC;
  

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploader_id" , nullable = false)
    private AppUser uploader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Video() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStorageKey(String storageKey) {
        this.storageKey = storageKey;
    }

    public void setThumbnailKey(String thumbnailKey) {
        this.thumbnailKey = thumbnailKey;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void setStatus(VideoStatus status) {
        this.status = status;
    }

    public void setVisibility(VideoVisibility visibility) {
        this.visibility = visibility;
    }

    public void setUploader(AppUser uploader) {
        this.uploader = uploader;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getThumbnailKey() {
        return thumbnailKey;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public String getContentType() {
        return contentType;
    }

    public VideoStatus getStatus() {
        return status;
    }

    public VideoVisibility getVisibility() {
        return visibility;
    }

    public AppUser getUploader() {
        return uploader;
    }

    public Category getCategory() {
        return category;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}