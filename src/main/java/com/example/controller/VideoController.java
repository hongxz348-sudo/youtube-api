
package com.example.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.VideoResponse;
import com.example.dto.VideoUpdateRequest;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.service.VideoService;
import com.example.service.VideoStorageService;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;
    private final VideoStorageService videoStorageService;
    private final AppUserRepository appUserRepository;

    public VideoController(
            VideoService videoService,
            VideoStorageService videoStorageService,
            AppUserRepository appUserRepository) {

        this.videoService = videoService;
        this.videoStorageService = videoStorageService;
        this.appUserRepository = appUserRepository;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadVideo(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("video") MultipartFile videoFile,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Title is required.");
        }

        AppUser uploader = appUserRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found."));

        try {

            String storageKey = videoStorageService.saveVideo(videoFile);

            Video video = new Video();

            video.setTitle(title.trim());
            video.setDescription(description);
            video.setStorageKey(storageKey);
            video.setFileSizeBytes(videoFile.getSize());
            video.setContentType(videoFile.getContentType());
            video.setUploader(uploader);
            video.setStatus(VideoStatus.READY);
            video.setVisibility(VideoVisibility.PUBLIC);

            Video savedVideo = videoService.createVideo(video);

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("id", savedVideo.getId());
            response.put("title", savedVideo.getTitle());
            response.put("description", savedVideo.getDescription());
            response.put("status", savedVideo.getStatus());
            response.put("visibility", savedVideo.getVisibility());
            response.put("createdAt", savedVideo.getCreatedAt());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not save video file.");
        }
    }

    @GetMapping
    public List<VideoResponse> getVideos() {
        List<Video> videos = videoService.getVideos();

        // Inizialize empty list for store video information
        List<VideoResponse> responses = new ArrayList<>();

        for (Video video : videos) {
            VideoResponse response = new VideoResponse(
                    video.getId(),
                    video.getTitle(),
                    video.getDescription(),
                    video.getStatus(),
                    video.getVisibility(),
                    video.getCreatedAt());
            responses.add(response);
        }
        return responses;
    }

    @GetMapping("{id}")
    public VideoResponse getVideo(@PathVariable UUID id) {
        Video video = videoService.getVideo(id);

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt());
    }

    @PutMapping("{id}")
    public VideoResponse updateVideo(
            @PathVariable UUID id,
            @RequestBody VideoUpdateRequest request) {
        Video video = videoService.updateVideo(id, request);
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt());
    }

    @PutMapping(value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VideoResponse replaceVideo(
            @PathVariable UUID id,
            @RequestParam("video") MultipartFile videoFile) throws IOException {

        Video existingVideo = videoService.getVideo(id);
        String oldStorageKey = existingVideo.getStorageKey();

        String newStorageKey = videoStorageService.saveVideo(videoFile);

        Video updatedVideo = videoService.replaceVideo(
                id,
                newStorageKey,
                videoFile.getSize(),
                videoFile.getContentType()
            );

        if (oldStorageKey != null && !oldStorageKey.equals(newStorageKey)) {
            videoStorageService.deleteVideo(oldStorageKey);
        }
        return new VideoResponse(
                updatedVideo.getId(),
                updatedVideo.getTitle(),
                updatedVideo.getDescription(),
                updatedVideo.getStatus(),
                updatedVideo.getVisibility(),
                updatedVideo.getCreatedAt());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVideo(@PathVariable UUID id) throws IOException{
        String videoPath = videoService.deleteVideo(id);
        videoStorageService.deleteVideo(videoPath);
        return ResponseEntity.ok("Video deleted successfully.");
    }
}
