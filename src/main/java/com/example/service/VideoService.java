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

    // For get Content type for support the HTML tag
    public String getVideoContentType(UUID id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        return video.getContentType();
    }

    private String getUploaderProfileUrl(AppUser uploader) {
        return uploader.getProfileKey() != null
                ? "/users/" + uploader.getId() + "/profile"
                : null;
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
            video.setStatus(VideoStatus.READY);

            Video savedVideo = videoRepository.save(video);

            String profileUrl = uploader.getProfileKey() != null
                    ? "/users/" + uploader.getId() + "/profile"
                    : null;

            return new VideoResponse(
                    savedVideo.getId(),
                    savedVideo.getTitle(),
                    savedVideo.getDescription(),
                    "/api/videos/" + savedVideo.getId() + "/thumbnail",
                    "/api/videos/" + savedVideo.getId() + "/stream",
                    savedVideo.getStatus(),
                    savedVideo.getVisibility(),
                    savedVideo.getCreatedAt(),
                    savedVideo.getUploader().getUsername(),
                    profileUrl);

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

    // Get all videos
    public List<VideoResponse> getVideos(Authentication authentication) {

        return videoRepository.findByVisibilityAndStatus(
                VideoVisibility.PUBLIC,
                VideoStatus.READY)
                .stream()
                .map(video -> {
                    AppUser uploader = video.getUploader();

                    return new VideoResponse(
                            video.getId(),
                            video.getTitle(),
                            video.getDescription(),
                            "/videos/" + video.getId() + "/thumbnail",
                            "/videos/" + video.getId() + "/stream",
                            video.getStatus(),
                            video.getVisibility(),
                            video.getCreatedAt(),
                            uploader.getUsername(),
                            getUploaderProfileUrl(uploader));
                })
                .toList();
    }

    // Get one video
    public VideoResponse getVideo(UUID id, Authentication authentication) {

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        AppUser uploader = video.getUploader();

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                "/videos/" + video.getId() + "/thumbnail",
                "/videos/" + video.getId() + "/stream",
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt(),
                uploader.getUsername(),
                getUploaderProfileUrl(uploader));
    }

    // Update video Information
    public VideoResponse updateVideo(UUID id, VideoUpdateRequest request, Authentication authentication) {

        String email = authentication.getName();

        AppUser uploader = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not founded"));

        String profileUrl = uploader.getProfileKey() != null
                ? "/users/" + uploader.getId() + "/profile"
                : null;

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

        AppUser uploaderId = updatedVideo.getUploader();

        return new VideoResponse(
                updatedVideo.getId(),
                updatedVideo.getTitle(),
                updatedVideo.getDescription(),
                "/videos/" + updatedVideo.getId() + "/thumbnail",
                "/videos/" + updatedVideo.getId() + "/stream",
                updatedVideo.getStatus(),
                updatedVideo.getVisibility(),
                updatedVideo.getCreatedAt(),
                uploader.getUsername(),
                getUploaderProfileUrl(uploaderId));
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

            AppUser uploader = updatedVideo.getUploader();

            return new VideoResponse(
                    updatedVideo.getId(),
                    updatedVideo.getTitle(),
                    updatedVideo.getDescription(),
                    "/api/videos/" + updatedVideo.getId() + "/thumbnail",
                    "/api/videos/" + updatedVideo.getId() + "/stream",
                    updatedVideo.getStatus(),
                    updatedVideo.getVisibility(),
                    updatedVideo.getCreatedAt(),
                    updatedVideo.getUploader().getUsername(),
                    getUploaderProfileUrl(uploader));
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

    // Loading thumnail
    public Resource loadThumbnail(UUID id) throws IOException {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        String thumbnailKey = video.getThumbnailKey();

        if (thumbnailKey == null || thumbnailKey.isBlank()) {
            throw new RuntimeException("Thumbnail not found");
        }

        return thumbnailStorageService.streamThumbnail(thumbnailKey);
    }

}
