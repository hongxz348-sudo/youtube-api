
package com.example.controller;

import java.io.IOException;
// import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoResponse;
import com.example.dto.VideoRequestDto;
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
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnail,
            @RequestPart("data") VideoRequestDto request,
            Authentication authentication) throws IOException {

        VideoResponse response = videoService.uploadVideo(request, videoFile, thumbnail, authentication);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all videos endpoint
    // @GetMapping
    // public ResponseEntity<List<VideoResponse>> getVideos() {
    //     return ResponseEntity.ok(videoService.getVideos());
    // }

    // Get one video endpoint
    @GetMapping("{id}")
    public ResponseEntity<VideoResponse> getVideo(@PathVariable UUID id) {
        return ResponseEntity.ok(videoService.getVideo(id));
    }

    // Search video and Pagination endpoint
    @GetMapping
    public ResponseEntity<Page<VideoResponse>> getVideos(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                videoService.searchVideos(keyword, page, size));
    }

    // Streaming endpoint
    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamVideo(@PathVariable UUID id) throws IOException {
        Resource resource = videoService.streamVideo(id);

        String contentType = videoService.getVideoContentType(id);
        MediaType mediaType = contentType != null
                ? MediaType.parseMediaType(contentType)
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .header("Accept-Ranges", "bytes")
                .contentType(mediaType)
                .body(resource);
    }

    // Load thumbnail
    @GetMapping("/{id}/thumbnail")
    public ResponseEntity<Resource> loadThumbnail(
            @PathVariable UUID id) throws IOException {

        Resource thumbnail = videoService.loadThumbnail(id);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(thumbnail);
    }

}
