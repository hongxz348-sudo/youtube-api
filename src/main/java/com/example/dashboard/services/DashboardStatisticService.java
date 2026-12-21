package com.example.dashboard.services;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.example.dashboard.dto.DashboardStatisticResponseDto;
import com.example.entity.VideoVisibility;
import com.example.repository.VideoRepository;

@Service
public class DashboardStatisticService {
    private final VideoRepository videoRepository;

    // Constructor injection
    public DashboardStatisticService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public DashboardStatisticResponseDto getMyStatistics(Authentication authentication) {

        String email = authentication.getName();

       
        long totalVideos = videoRepository.countByUploader_Email(email);

        // Count videos by visibility
        long publicVideos = videoRepository.countByUploader_EmailAndVisibility(email, VideoVisibility.PUBLIC);

        long privateVideos = videoRepository.countByUploader_EmailAndVisibility(email, VideoVisibility.PRIVATE);

        long unlistedVideos = videoRepository.countByUploader_EmailAndVisibility(email, VideoVisibility.UNLISTED);

        // Return statistics
        return new DashboardStatisticResponseDto(
            totalVideos,
            publicVideos,
            privateVideos,
            unlistedVideos
        );
    }
}
