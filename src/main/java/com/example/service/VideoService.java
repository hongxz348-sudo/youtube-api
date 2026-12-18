package com.example.service;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoResponse;
import com.example.dto.VideoUpdateRequest;
import com.example.dto.VideoUploadRequestDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoRepository;

import jakarta.transaction.Transactional;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoStorageService videoStorageService;
    private final AppUserRepository appUserRepository;
    private final ThumbnailStorageService thumbnailStorageService;

    public VideoService(VideoRepository videoRepository, VideoStorageService videoStorageService,
            AppUserRepository appUserRepository, ThumbnailStorageService thumbnailStorageService) {
        this.videoRepository = videoRepository;
        this.videoStorageService = videoStorageService;
        this.appUserRepository = appUserRepository;
        this.thumbnailStorageService = thumbnailStorageService;
    }

    // Upload video
    @Transactional(rollbackOn = IOException.class)
    public VideoResponse uploadVideo(
            VideoUploadRequestDto request,
            MultipartFile videoFile,
            MultipartFile thumbnail,
            Authentication authentication) throws IOException {

        String email = authentication.getName();

        AppUser uploader = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not founded"));

        String storageKey = null;
        String thumbnailKey = null;
        try {
            storageKey = videoStorageService.saveVideo(videoFile);

            if (thumbnail != null && !thumbnail.isEmpty()) {
                thumbnailKey = thumbnailStorageService.saveThumbnail(thumbnail);
            }

            Video video = new Video();
            video.setTitle(request.getTitle());
            video.setDescription(request.getDescription());
            video.setVisibility(request.getVisibility());
            video.setStorageKey(storageKey);
            video.setThumbnailKey(thumbnailKey);
            video.setFileSizeBytes(videoFile.getSize());
            video.setContentType(videoFile.getContentType());
            video.setUploader(uploader);

            Video savedVideo = videoRepository.save(video);

            return new VideoResponse(
                    savedVideo.getId(),
                    savedVideo.getTitle(),
                    savedVideo.getDescription(),
                    "/api/videos/" + savedVideo.getId() + "/thumbnail",
                    "/api/videos/" + savedVideo.getId() + "/stream",
                    savedVideo.getStatus(),
                    savedVideo.getVisibility(),
                    savedVideo.getCreatedAt(),
                    savedVideo.getUploader().getUsername());

        } catch (IOException | RuntimeException ex) {

            if (storageKey != null) {
                try {
                    videoStorageService.deleteVideo(storageKey);
                } catch (IOException cleanupException) {
                    ex.addSuppressed(cleanupException);
                }
            }

            if (thumbnailKey != null) {
                try {
                    thumbnailStorageService.deleteThumnail(thumbnailKey);
                } catch (IOException cleanupException) {
                    ex.addSuppressed(cleanupException);
                }
            }

            throw ex;
        }
    }

    // Get all video
    public List<VideoResponse> getVideos() {
        return videoRepository.findByVisibilityAndStatus(
                VideoVisibility.PUBLIC,
                VideoStatus.READY)
                .stream()
                .map(video -> new VideoResponse(
                        video.getId(),
                        video.getTitle(),
                        video.getDescription(),
                        "/api/videos/" + video.getId() + "/thumbnail",
                        "/api/videos/" + video.getId() + "/stream",
                        video.getStatus(),
                        video.getVisibility(),
                        video.getCreatedAt(),
                        video.getUploader().getUsername()))
                .toList();
    }

    // Get one video
    public VideoResponse getVideo(UUID id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not founded"));

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                "/api/videos/" + video.getId() + "/thumbnail",
                "/api/videos/" + video.getId() + "/stream",
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt(),
                video.getUploader().getUsername());
    }

    // Update video Information
    public VideoResponse updateVideo(UUID id, VideoUpdateRequest request) {

        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        if (request.getTitle() != null) {
            existingVideo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            existingVideo.setDescription(request.getDescription());
        }
        if (request.getVisibility() != null) {
            existingVideo.setVisibility(request.getVisibility());
        }

        Video updatedVideo = videoRepository.save(existingVideo);

        return new VideoResponse(
                updatedVideo.getId(),
                updatedVideo.getTitle(),
                updatedVideo.getDescription(),
                "/api/videos/" + updatedVideo.getId() + "/thumbnail",
                "/api/videos/" + updatedVideo.getId() + "/stream",
                updatedVideo.getStatus(),
                updatedVideo.getVisibility(),
                updatedVideo.getCreatedAt(),
                updatedVideo.getUploader().getUsername());
    }

    // Update video file
    public VideoResponse replaceVideo(UUID id, MultipartFile videoFile) throws IOException {

        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        String oldStorageKey = existingVideo.getStorageKey();
        String newStorageKey = videoStorageService.saveVideo(videoFile);
        try {
            existingVideo.setStorageKey(newStorageKey);
            existingVideo.setFileSizeBytes(videoFile.getSize());
            existingVideo.setContentType(videoFile.getContentType());

            Video updatedVideo = videoRepository.save(existingVideo);

            if (oldStorageKey != null && !oldStorageKey.equals(newStorageKey)) {
                videoStorageService.deleteVideo(oldStorageKey);
            }
            return new VideoResponse(
                    updatedVideo.getId(),
                    updatedVideo.getTitle(),
                    updatedVideo.getDescription(),
                    "/api/videos/" + updatedVideo.getId() + "/thumbnail",
                    "/api/videos/" + updatedVideo.getId() + "/stream",
                    updatedVideo.getStatus(),
                    updatedVideo.getVisibility(),
                    updatedVideo.getCreatedAt(),
                    updatedVideo.getUploader().getUsername());
        } catch (RuntimeException e) {
            videoStorageService.deleteVideo(newStorageKey);
            throw e;
        }
    }

    // Delete video
    @Transactional
    public void deleteVideo(UUID id) throws IOException {
        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        String storageKey = existingVideo.getStorageKey();

        videoRepository.delete(existingVideo);
        videoRepository.flush();

        videoStorageService.deleteVideo(storageKey);
    }

    // Video Streaming
    public Resource streamVideo(UUID id) throws IOException {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        return videoStorageService.streamVideo(video.getStorageKey());
    }

}
