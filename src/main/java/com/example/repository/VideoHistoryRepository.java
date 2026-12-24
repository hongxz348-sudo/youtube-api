package com.example.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.VideoHistory;

public interface VideoHistoryRepository
        extends JpaRepository<VideoHistory, UUID> {

    Optional<VideoHistory> findByUser_IdAndVideo_Id(
            UUID userId,
            UUID videoId);

    List<VideoHistory> findByUser_IdOrderByLastWatchedAtDesc(UUID userId);
}
