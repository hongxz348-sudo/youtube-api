
package com.example.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.entity.VideoLike;
import com.example.repository.VideoLikeRepository;

@Service
public class VideoLikeService {

    private final VideoLikeRepository videoLikeRepository;

    public VideoLikeService(VideoLikeRepository videoLikeRepository) {
        this.videoLikeRepository = videoLikeRepository;
    }

    // Create
    public VideoLike createLike(VideoLike videoLike) {

        boolean alreadyLiked = videoLikeRepository.existsByUserAndVideo(
                videoLike.getUser(),
                videoLike.getVideo());
                
        if (alreadyLiked) {
            throw new RuntimeException("You already liked this video");
        }

        return videoLikeRepository.save(videoLike);
    }

    // Read all
    public List<VideoLike> getLikes() {
        return videoLikeRepository.findAll();
    }

    // Read one
    public VideoLike getLike(UUID id) {
        return videoLikeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Like not found"));
    }

    // Update
    public VideoLike updateLike(UUID id, VideoLike updatedLike) {

        VideoLike existingLike = videoLikeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Like not found"));

        existingLike.setUser(updatedLike.getUser());
        existingLike.setVideo(updatedLike.getVideo());

        return videoLikeRepository.save(existingLike);
    }

    // Delete
    public void deleteLike(UUID id) {
        videoLikeRepository.deleteById(id);
    }
}
