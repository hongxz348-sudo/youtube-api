
package com.example.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoResponse;
import com.example.dto.VideoUpdateRequest;
import com.example.dto.VideoUploadRequestDto;
import com.example.service.VideoService;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }


    // Upload video endpoint
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoResponse> uploadVideo(
            @RequestPart("video") MultipartFile videoFile,
            @RequestPart(value = "thumbnail",required = false) MultipartFile thumbnail,
            @RequestPart("data") VideoUploadRequestDto request,
            Authentication authentication) throws IOException {

        VideoResponse response = videoService.uploadVideo(request, videoFile, thumbnail, authentication);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all videos endpoint
    @GetMapping
    public ResponseEntity<List<VideoResponse>> getVideos() {
        return ResponseEntity.ok(videoService.getVideos());
    }

    // Get video one endpoint
    @GetMapping("{id}")
    public ResponseEntity<VideoResponse> getVideo(@PathVariable UUID id) {
        return ResponseEntity.ok(videoService.getVideo(id));
    }

    // Update video infomation endpoint
    @PutMapping("{id}")
    public ResponseEntity<VideoResponse> updateVideo(
            @PathVariable UUID id,
            @RequestBody VideoUpdateRequest request) {
        return ResponseEntity.ok(videoService.updateVideo(id, request));
    }

    // Update file endpoint
    @PutMapping(value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoResponse> replaceVideo(
            @PathVariable UUID id,
            @RequestParam("video") MultipartFile videoFile) throws IOException {

        return ResponseEntity.ok(videoService.replaceVideo(id, videoFile));
    }

    // Delete endpoint
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVideo(@PathVariable UUID id) throws IOException {
        videoService.deleteVideo(id);
        return ResponseEntity.ok("Video deleted successfully.");
    }

    // Streaming endpoint
    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamVideo(@PathVariable UUID id) throws IOException {
        Resource resource = videoService.streamVideo(id);

        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("video/mp4"))
                .body(resource);
    }
}
