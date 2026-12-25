package com.example.user.mapper;

import org.springframework.stereotype.Component;

import com.example.dto.VideoCategoryResponseDto;
import com.example.entity.Category;
import com.example.entity.Video;
import com.example.user.dto.DashboardVideoResponseDto;

@Component
public class DashboardVideoMapper {

        public DashboardVideoResponseDto toResponse(Video video) {

                String thumbnailUrl = video.getThumbnailKey() != null
                                ? "/videos/" + video.getId() + "/thumbnail"
                                : null;

                String videoUrl = video.getStorageKey() != null
                                ? "/videos/" + video.getId() + "/stream"
                                : null;

                Category category = video.getCategory();
                VideoCategoryResponseDto categoryResponse = category != null
                                ? new VideoCategoryResponseDto(
                                                category.getId(),
                                                category.getName(),
                                                category.getDescription())
                                : null;

                return new DashboardVideoResponseDto(
                                video.getId(),
                                video.getTitle(),
                                video.getDescription(),
                                thumbnailUrl,
                                videoUrl,
                                video.getStatus(),
                                video.getVisibility(),
                                video.getViewCount(),
                                video.getCreatedAt(),
                                category != null ? category.getId() : null,
                                categoryResponse);
        }
}