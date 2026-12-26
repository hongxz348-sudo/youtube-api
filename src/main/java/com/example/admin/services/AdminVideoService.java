package com.example.admin.services;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.admin.dto.AdminVideoResponseDto;
import com.example.admin.dto.AdminVideoVisibilityRequestDto;
import com.example.entity.Category;
import com.example.entity.Video;
import com.example.entity.VideoVisibility;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoStorageService;

import jakarta.transaction.Transactional;

@Service
public class AdminVideoService {

    private static final int MAX_PAGE_SIZE = 100;

    private final VideoRepository videoRepository;
    private final VideoStorageService videoStorageService;
    private final ThumbnailStorageService thumbnailStorageService;

    public AdminVideoService(
            VideoRepository videoRepository,
            VideoStorageService videoStorageService,
            ThumbnailStorageService thumbnailStorageService) {
        this.videoRepository = videoRepository;
        this.videoStorageService = videoStorageService;
        this.thumbnailStorageService = thumbnailStorageService;
    }

    public Page<AdminVideoResponseDto> getVideos(
            String search,
            String uploaderName,
            VideoVisibility visibility,
            Instant fromDate,
            Instant toDate,
            int page,
            int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100");
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "fromDate must be before or equal to toDate");
        }

        String keyword = search == null || search.isBlank()
                ? null
                : search.trim();
        String uploaderKeyword = uploaderName == null || uploaderName.isBlank()
                ? null
                : uploaderName.trim();
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending());

        return videoRepository.findAdminVideos(
                keyword,
                uploaderKeyword,
                visibility,
                fromDate,
                toDate,
                pageable)
                .map(this::toResponse);
    }

    public AdminVideoResponseDto getVideo(UUID id) {
        return toResponse(findVideo(id));
    }

    @Transactional
    public AdminVideoResponseDto changeVisibility(
            UUID id,
            AdminVideoVisibilityRequestDto request) {
        Video video = findVideo(id);
        video.setVisibility(request.getVisibility());
        return toResponse(videoRepository.save(video));
    }

    @Transactional(rollbackOn = IOException.class)
    public void deleteVideo(UUID id) throws IOException {
        Video video = findVideo(id);
        try {
            videoRepository.delete(video);
            videoRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Video cannot be deleted because related records exist",
                    exception);
        }

        videoStorageService.deleteVideo(video.getStorageKey());
        thumbnailStorageService.deleteThumnail(video.getThumbnailKey());
    }

    private Video findVideo(UUID id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Video not found"));
    }

    private AdminVideoResponseDto toResponse(Video video) {
        Category category = video.getCategory();
        return new AdminVideoResponseDto(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                video.getThumbnailKey() == null
                        ? null
                        : "/api/videos/" + video.getId() + "/thumbnail",
                video.getStorageKey() == null
                        ? null
                        : "/api/videos/" + video.getId() + "/stream",
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt(),
                video.getUploader().getId(),
                video.getUploader().getUsername(),
                video.getUploader().getEmail(),
                video.getDurationSeconds(),
                video.getViewCount() == null ? 0L : video.getViewCount(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName());
    }
}
