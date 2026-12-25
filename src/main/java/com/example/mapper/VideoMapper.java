package com.example.mapper;

import org.springframework.stereotype.Component;

import com.example.dto.VideoResponse;
import com.example.dto.VideoCategoryResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Category;
import com.example.entity.Video;

@Component
public class VideoMapper {

    public VideoResponse toResponse(Video video) {

        AppUser uploader = video.getUploader();

        String thumbnailUrl = video.getThumbnailKey() != null
                ? "/videos/" + video.getId() + "/thumbnail"
                : null;

        String videoUrl = video.getStorageKey() != null
                ? "/videos/" + video.getId() + "/stream"
                : null;

        String profileUrl = uploader.getProfileKey() != null
                ? "/users/" + uploader.getId() + "/profile"
                : null;

        Category category = video.getCategory();
        VideoCategoryResponseDto categoryResponse = category != null
                ? new VideoCategoryResponseDto(
                        category.getId(),
                        category.getName(),
                        category.getDescription())
                : null;

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                thumbnailUrl,
                videoUrl,
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt(),
                uploader.getUsername(),
                profileUrl,
                video.getDurationSeconds(),
                video.getViewCount() != null
                        ? video.getViewCount()
                        : 0L,
                category != null ? category.getId() : null,
                categoryResponse
        );
    }
}