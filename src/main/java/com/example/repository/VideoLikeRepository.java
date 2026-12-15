package com.example.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoLike;

public interface VideoLikeRepository extends JpaRepository<VideoLike,UUID> {
   boolean existsByUserAndVideo(AppUser user, Video video);
}
