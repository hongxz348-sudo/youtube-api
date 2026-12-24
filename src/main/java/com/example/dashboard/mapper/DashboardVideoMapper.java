package com.example.dashboard.mapper;

import org.springframework.stereotype.Component;

import com.example.dashboard.dto.DashboardVideoResponseDto;
import com.example.entity.Video;

@Component
public class DashboardVideoMapper {

        public DashboardVideoResponseDto toResponse(Video video) {

                String thumbnailUrl = video.getThumbnailKey() != null
                                ? "/videos/" + video.getId() + "/thumbnail"
                                : null;

                String videoUrl = video.getStorageKey() != null
                                ? "/videos/" + video.getId() + "/stream"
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
                                video.getCreatedAt());
        }
}