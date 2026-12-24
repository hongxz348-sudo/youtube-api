package com.example.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.VideoLikeRequestDto;
import com.example.dto.VideoLikeResponseDto;
import com.example.dto.VideoLikeStatusResponseDto;
import com.example.services.VideoLikeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/video-likes")
public class VideoLikeController {

    private final VideoLikeService videoLikeService;

    public VideoLikeController(VideoLikeService videoLikeService) {
        this.videoLikeService = videoLikeService;
    }

    @PostMapping
    public ResponseEntity<VideoLikeResponseDto> createLike(
            @Valid @RequestBody VideoLikeRequestDto request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(videoLikeService.createLike(request, authentication));
    }

    @GetMapping
    public ResponseEntity<List<VideoLikeResponseDto>> getLikes(
            Authentication authentication) {
        return ResponseEntity.ok(videoLikeService.getLikes(authentication));
    }

    @GetMapping("/{videoId}/status")
    public ResponseEntity<VideoLikeStatusResponseDto> getStatus(
            @PathVariable UUID videoId,
            Authentication authentication) {
        return ResponseEntity.ok(
                videoLikeService.getStatus(videoId, authentication));
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<Void> deleteLike(
            @PathVariable UUID videoId,
            Authentication authentication) {
        videoLikeService.deleteLike(videoId, authentication);
        return ResponseEntity.noContent().build();
    }
}
