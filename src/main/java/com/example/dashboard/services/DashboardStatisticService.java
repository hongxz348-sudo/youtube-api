package com.example.dashboard.services;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.example.dashboard.dto.DashboardStatisticResponseDto;
import com.example.dashboard.dto.DashboardVideoPerformanceDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.SubscriptionRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

@Service
public class DashboardStatisticService {
    private final VideoRepository videoRepository;
    private final AppUserRepository appUserRepository;
    private final VideoLikeRepository videoLikeRepository;
    private final CommentRepository commentRepository;
    private final SubscriptionRepository subscriptionRepository;

    // Constructor injection
    public DashboardStatisticService(
            VideoRepository videoRepository,
            AppUserRepository appUserRepository,
            VideoLikeRepository videoLikeRepository,
            CommentRepository commentRepository,
            SubscriptionRepository subscriptionRepository) {
        this.videoRepository = videoRepository;
        this.appUserRepository = appUserRepository;
        this.videoLikeRepository = videoLikeRepository;
        this.commentRepository = commentRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public DashboardStatisticResponseDto getMyStatistics(Authentication authentication) {

        String email = authentication.getName();

        AppUser currentUser = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        long totalVideos = videoRepository.countByUploader_Email(email);

        // Count videos by visibility
        long publicVideos = videoRepository.countByUploader_EmailAndVisibility(email, VideoVisibility.PUBLIC);

        long privateVideos = videoRepository.countByUploader_EmailAndVisibility(email, VideoVisibility.PRIVATE);

        long unlistedVideos = videoRepository.countByUploader_EmailAndVisibility(email, VideoVisibility.UNLISTED);

        List<Video> videos = videoRepository.findByUploader_Email(email);

        List<DashboardVideoPerformanceDto> videoPerformance = videos.stream()
                .map(video -> {
                    long viewCount = video.getViewCount() == null
                            ? 0L
                            : video.getViewCount();
                    long likeCount = videoLikeRepository
                            .countByVideo_Id(video.getId());
                    long commentCount = commentRepository
                            .countByVideo_Id(video.getId());

                    return new DashboardVideoPerformanceDto(
                            video.getId(),
                            video.getTitle(),
                            viewCount,
                            likeCount,
                            commentCount,
                            video.getCreatedAt());
                })
                .toList();

        long totalViews = videoPerformance.stream()
                .mapToLong(DashboardVideoPerformanceDto::viewCount)
                .sum();
        long totalLikes = videoPerformance.stream()
                .mapToLong(DashboardVideoPerformanceDto::likeCount)
                .sum();
        long totalComments = videoPerformance.stream()
                .mapToLong(DashboardVideoPerformanceDto::commentCount)
                .sum();
        long subscriberCount = subscriptionRepository
                .countByChannelId(currentUser.getId());

        List<DashboardVideoPerformanceDto> topVideos =
                videoPerformance.stream()
                        .sorted(
                                Comparator
                                        .comparingLong(
                                                DashboardVideoPerformanceDto::viewCount)
                                        .reversed()
                                        .thenComparing(
                                                DashboardVideoPerformanceDto::createdAt,
                                                Comparator.reverseOrder()))
                        .limit(3)
                        .toList();

        // Return statistics
        return new DashboardStatisticResponseDto(
            totalVideos,
            publicVideos,
            privateVideos,
            unlistedVideos,
            totalViews,
            totalLikes,
            totalComments,
            subscriberCount,
            videoPerformance,
            topVideos
        );
    }
}
