package com.example.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

@Repository
public interface VideoRepository extends JpaRepository<Video, UUID> {
    List<Video> findByVisibilityAndStatus(
            VideoVisibility visibility,
            VideoStatus status);
}
