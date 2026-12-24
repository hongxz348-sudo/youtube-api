package com.example.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoLike;

public interface VideoLikeRepository extends JpaRepository<VideoLike,UUID> {
   boolean existsByUser_IdAndVideo_Id(UUID userId, UUID videoId);

   Optional<VideoLike> findByUser_IdAndVideo_Id(UUID userId, UUID videoId);

   List<VideoLike> findByUser_Id(UUID userId);

   List<VideoLike> findByUser_IdOrderByCreatedAtDesc(UUID userId);

   List<VideoLike> findByVideo_IdOrderByCreatedAtDesc(UUID videoId);

   long countByVideo_Id(UUID videoId);
}
