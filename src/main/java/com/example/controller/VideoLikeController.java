
package com.example.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.entity.VideoLike;
import com.example.service.VideoLikeService;

@RestController
@RequestMapping("/api/video-likes")
public class VideoLikeController {

    // Constructor Injection
    private final VideoLikeService videoLikeService;

    public VideoLikeController(VideoLikeService videoLikeService) {
        this.videoLikeService = videoLikeService;
    }

    // Like a video
    @PostMapping
    public ResponseEntity<VideoLike> createLike(
            @RequestBody VideoLike videoLike) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(videoLikeService.createLike(videoLike));
    }

    // Get all likes
    @GetMapping
    public ResponseEntity<List<VideoLike>> getLikes() {
        return ResponseEntity.ok(videoLikeService.getLikes());
    }

    // Get like by ID
    @GetMapping("/{id}")
    public ResponseEntity<VideoLike> getLike(@PathVariable UUID id) {
        return ResponseEntity.ok(videoLikeService.getLike(id));
    }

    // Unlike a video
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLike(@PathVariable UUID id) {
        videoLikeService.deleteLike(id);
        return ResponseEntity.noContent().build();
    }
}
