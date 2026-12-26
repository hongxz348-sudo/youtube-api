package com.example.services;

import java.io.IOException;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.core.io.Resource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.VideoRequestDto;
import com.example.dto.VideoResponse;
import com.example.entity.AppUser;
import com.example.entity.Category;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.mapper.VideoMapper;
import com.example.repository.AppUserRepository;
import com.example.repository.CategoryRepository;
import com.example.repository.VideoRepository;

import jakarta.transaction.Transactional;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoStorageService videoStorageService;
    private final AppUserRepository appUserRepository;
    private final ThumbnailStorageService thumbnailStorageService;
    private final VideoMapper videoMapper;
    private final VideoMetadataService videoMetadataService;
    private final VideoHistoryService videoHistoryService;
    private final CategoryRepository categoryRepository;

    public VideoService(
            VideoRepository videoRepository,
            VideoStorageService videoStorageService,
            AppUserRepository appUserRepository,
            ThumbnailStorageService thumbnailStorageService,
            VideoMapper videoMapper,
            VideoMetadataService videoMetadataService,
            VideoHistoryService videoHistoryService,
            CategoryRepository categoryRepository) {
        this.videoRepository = videoRepository;
        this.videoStorageService = videoStorageService;
        this.appUserRepository = appUserRepository;
        this.thumbnailStorageService = thumbnailStorageService;
        this.videoMapper = videoMapper;
        this.videoMetadataService = videoMetadataService;
        this.videoHistoryService = videoHistoryService;
        this.categoryRepository = categoryRepository;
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

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));

        String storageKey = null;
        String thumbnailKey = null;

        try {
            storageKey = videoStorageService.saveVideo(videoFile);

            Long duration = videoMetadataService.getVideoDuration(
                    videoStorageService.getVideoPath(storageKey).toString());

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
            video.setCategory(category);
            video.setStatus(VideoStatus.READY);
            video.setDurationSeconds(duration);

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

    // Get one video
    @Transactional
    public VideoResponse getVideo(UUID videoId, Authentication authentication) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        if ((video.getVisibility() == VideoVisibility.PRIVATE
                || video.getVisibility() == VideoVisibility.UNLISTED)
                && !isOwner(video, authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to watch this video.");
        }

        videoRepository.incrementViewCount(videoId);

        Video updatedVideo = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        videoHistoryService.record(authentication, updatedVideo);

        return videoMapper.toResponse(updatedVideo);
    }

    // Search and Pagination
    @Transactional
    public Page<VideoResponse> searchVideos(
            String keyword,
            UUID categoryId,
            int page,
            int size) {

        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to 0");
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException("Size must be between 1 and 50");
        }

        Pageable pageable = PageRequest.of(page, size);

        String searchKeyword = (keyword == null || keyword.isBlank())
                ? null
                : keyword.trim();

        return videoRepository.searchVideos(
                searchKeyword,
                categoryId,
                VideoVisibility.PUBLIC,
                VideoStatus.READY,
                pageable
            ).map(videoMapper::toResponse);
    }

    // Video Streaming
    public Resource streamVideo(UUID id, Authentication authentication)
            throws IOException {

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Video not found"));

        // PUBLIC: Everyone can watch
        if (video.getVisibility() == VideoVisibility.PUBLIC) {
            return videoStorageService.streamVideo(video.getStorageKey());
        }

        // UNLISTED and PRIVATE: Owner only
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !video.getUploader().getEmail()
                        .equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to watch this video.");
        }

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

    private boolean isOwner(Video video, Authentication authentication) {
        return authentication != null
                && !(authentication instanceof AnonymousAuthenticationToken)
                && video.getUploader().getEmail()
                        .equals(authentication.getName());
    }

}
