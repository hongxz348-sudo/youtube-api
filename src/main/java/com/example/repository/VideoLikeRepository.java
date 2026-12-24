package com.example.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.entity.VideoLike;

public interface VideoLikeRepository extends JpaRepository<VideoLike,UUID> {
   boolean existsByUser_IdAndVideo_Id(UUID userId, UUID videoId);

   Optional<VideoLike> findByUser_IdAndVideo_Id(UUID userId, UUID videoId);

   List<VideoLike> findByUser_Id(UUID userId);

   List<VideoLike> findByUser_IdOrderByCreatedAtDesc(UUID userId);

   List<VideoLike> findByVideo_IdOrderByCreatedAtDesc(UUID videoId);

   long countByVideo_Id(UUID videoId);

   @Query("""
           SELECT COUNT(l) FROM VideoLike l
           WHERE l.video.uploader.email = :email
           AND (:startDate IS NULL OR l.createdAt >= :startDate)
           AND (:endDate IS NULL OR l.createdAt <= :endDate)
           """)
   long countReportLikes(
           @Param("email") String email,
           @Param("startDate") Instant startDate,
           @Param("endDate") Instant endDate);
}
