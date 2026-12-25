package com.example.user.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoRequestDto;
import com.example.entity.AppUser;
import com.example.entity.Category;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.CategoryRepository;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoStorageService;
import com.example.user.dto.DashboardVideoResponseDto;
import com.example.user.mapper.DashboardVideoMapper;

@Service
public class DashboardVideoService {
    private final VideoRepository videoRepository;
    private final AppUserRepository appUserRepository;
    private final VideoStorageService videoStorageService;
    private final ThumbnailStorageService thumbnailStorageService;
    private final DashboardVideoMapper dashboardVideoMapper;
    private final CategoryRepository categoryRepository;

    public DashboardVideoService(
        VideoRepository videoRepository,
        AppUserRepository appUserRepository,
        VideoStorageService videoStorageService,
        ThumbnailStorageService thumbnailStorageService,
        DashboardVideoMapper dashboardVideoMapper,
        CategoryRepository categoryRepository
    ) {
        this.videoRepository = videoRepository;
        this.appUserRepository = appUserRepository;
        this.videoStorageService = videoStorageService;
        this.thumbnailStorageService = thumbnailStorageService;
        this.dashboardVideoMapper = dashboardVideoMapper;
        this.categoryRepository = categoryRepository;
    }

    // Listing all my videos
    public Page<DashboardVideoResponseDto> getMyVideos(
            Authentication authentication,
            String keyword,
            VideoVisibility visibility,
            VideoStatus status,
            int page,
            int size
        ) {
        String email = authentication.getName();

        if (page < 0) {
            throw new IllegalArgumentException("Page must not be negative");
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException("Size must be between 1 and 50");
        }

        String searchKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Pageable pageable = PageRequest.of(page, size ,Sort.by("createdAt").descending());

        return videoRepository.findDashboardVideos(
            email,
            searchKeyword,
            visibility,
            status,
            pageable
        ).map(dashboardVideoMapper::toResponse);
    }

    public List<DashboardVideoResponseDto> getRecentVideos(
            Authentication authentication,
            int limit) {
        if (limit < 1 || limit > 50) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 50");
        }

        Pageable pageable = PageRequest.of(
                0,
                limit,
                Sort.by("createdAt").descending());

        return videoRepository.findByUploader_EmailOrderByCreatedAtDesc(
                authentication.getName(),
                pageable)
                .map(dashboardVideoMapper::toResponse)
                .getContent();
    }

    // Update videos
    @Transactional(rollbackFor = IOException.class)
    public DashboardVideoResponseDto updateVideo(
            UUID videoId,
            VideoRequestDto request,
            MultipartFile videoFile,
            MultipartFile thumbnailFile,
            Authentication authentication) throws IOException {
        String currentUserEmail = authentication.getName();

        AppUser uploader = appUserRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        if (!video.getUploader().getId().equals(uploader.getId())) {
            throw new RuntimeException("You cannot update this video");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        String oldStorageKey = video.getStorageKey();
        String oldThumbnailKey = video.getThumbnailKey();

        String newStorageKey = null;
        String newThumbnailKey = null;

        try {
            if (videoFile != null && !videoFile.isEmpty()) {

                newStorageKey = videoStorageService.saveVideo(videoFile);

                video.setStorageKey(newStorageKey);
                video.setFileSizeBytes(videoFile.getSize());
                video.setContentType(videoFile.getContentType());
            }

            if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
                newThumbnailKey = thumbnailStorageService.saveThumbnail(thumbnailFile);

                video.setThumbnailKey(newThumbnailKey);
            }

            video.setTitle(request.getTitle());
            video.setDescription(request.getDescription());
            video.setVisibility(request.getVisibility());
            video.setCategory(category);

            videoRepository.save(video);

            final String newVideoKey = newStorageKey;
            final String newThumbKey = newThumbnailKey;

            if (!TransactionSynchronizationManager.isSynchronizationActive()) {
                throw new IllegalStateException(
                        "No active transaction synchronization");
            }

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_COMMITTED) {
                        // Delete old files only if replaced
                        if (newVideoKey != null) {
                            try {
                                videoStorageService.deleteVideo(oldStorageKey);
                            } catch (IOException e) {
                                System.err.println("Could not delete old video: " + e.getMessage());
                            }
                        }

                        if (newThumbKey != null) {
                            try {
                                thumbnailStorageService.deleteThumnail(oldThumbnailKey);
                            } catch (IOException e) {
                                System.err.println("Could not delete old thumbnail: " + e.getMessage());
                            }
                        }

                    } else {
                        // Transaction rolled back:
                        // Delete newly uploaded files
                        try {
                            videoStorageService.deleteVideo(newVideoKey);
                        } catch (IOException e) {
                            System.err.println("Could not delete new video: " + e.getMessage());
                        }

                        try {
                            thumbnailStorageService.deleteThumnail(newThumbKey);
                        } catch (IOException e) {
                            System.err.println("Could not delete new thumbnail: " + e.getMessage());
                        }
                    }
                }
            });

            return dashboardVideoMapper.toResponse(video);
        } catch (IOException | RuntimeException exception) {
            try {
                videoStorageService.deleteVideo(newStorageKey);
            } catch (IOException cleanupError) {
                exception.addSuppressed(cleanupError);
            }

            try {
                thumbnailStorageService.deleteThumnail(newThumbnailKey);
            } catch (IOException cleanupError) {
                exception.addSuppressed(cleanupError);
            }
            throw exception;
        }
    }

    // Delete video
    @Transactional
    public void deleteVideo(UUID id, Authentication authentication) throws IOException {
        String currentUserEmail = authentication.getName();

        AppUser uploader = appUserRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        if (!video.getUploader().getId().equals(uploader.getId())) {
            throw new RuntimeException("You cannot delete this video");
        }

        String storageKey = video.getStorageKey();
        String thumbnailKey = video.getThumbnailKey();

        videoRepository.delete(video);
        videoRepository.flush();

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

            @Override
            public void afterCompletion(int status) {

                if (status == TransactionSynchronization.STATUS_COMMITTED) {
                    try {

                        // The video don't checking because it required field
                        videoStorageService.deleteVideo(storageKey);

                        // It's optional field
                        if (thumbnailKey != null && !thumbnailKey.isBlank()) {
                            thumbnailStorageService.deleteThumnail(thumbnailKey);
                        }

                    } catch (IOException exception) {
                        // Log this error and arrange cleanup/retry.
                        exception.printStackTrace();
                    }
                }
            }
        });
    }

}
