package com.example.service;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoRequestDto;
import com.example.dto.VideoResponse;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.mapper.VideoMapper;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoRepository;

import jakarta.transaction.Transactional;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoStorageService videoStorageService;
    private final AppUserRepository appUserRepository;
    private final ThumbnailStorageService thumbnailStorageService;
    private final VideoMapper videoMapper;

    public VideoService(
        VideoRepository videoRepository,
        VideoStorageService videoStorageService,
        AppUserRepository appUserRepository,
        ThumbnailStorageService thumbnailStorageService,
        VideoMapper videoMapper
    ) {
        this.videoRepository = videoRepository;
        this.videoStorageService = videoStorageService;
        this.appUserRepository = appUserRepository;
        this.thumbnailStorageService = thumbnailStorageService;
        this.videoMapper = videoMapper;
    };

    // For get Content type for support the HTML tag
    public String getVideoContentType(UUID id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        return video.getContentType();
    }


    // Upload video
    @Transactional(rollbackOn = IOException.class)
    public VideoResponse uploadVideo(
            VideoRequestDto request,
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

            return videoMapper.toResponse(savedVideo);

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
    public List<VideoResponse> getVideos() {

        return videoRepository.findByVisibilityAndStatus(
                VideoVisibility.PUBLIC,
                VideoStatus.READY)
                .stream()
                .map(video -> {
                    return videoMapper.toResponse(video);
                })
                .toList();
    }

    // Get one video
    public VideoResponse getVideo(UUID videoId) {
        Video video = videoRepository
            .findByIdAndVisibilityAndStatus(
                    videoId,
                    VideoVisibility.PUBLIC,
                    VideoStatus.READY
            )
            .orElseThrow(() ->
                    new RuntimeException("Video not found")
            );
        return videoMapper.toResponse(video);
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
