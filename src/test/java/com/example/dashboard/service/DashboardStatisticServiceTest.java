package com.example.dashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import com.example.dashboard.dto.DashboardStatisticResponseDto;
import com.example.dashboard.services.DashboardStatisticService;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.SubscriptionRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

class DashboardStatisticServiceTest {

    @Test
    void returnsPerformanceMetricsForAuthenticatedUser() {
        VideoRepository videoRepository = mock(VideoRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        VideoLikeRepository videoLikeRepository =
                mock(VideoLikeRepository.class);
        CommentRepository commentRepository =
                mock(CommentRepository.class);
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);
        DashboardStatisticService service = new DashboardStatisticService(
                videoRepository,
                appUserRepository,
                videoLikeRepository,
                commentRepository,
                subscriptionRepository);

        UUID userId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        AppUser user = mock(AppUser.class);
        Video video = mock(Video.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("creator@example.com");
        when(appUserRepository.findByEmail("creator@example.com"))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);
        when(videoRepository.countByUploader_Email("creator@example.com"))
                .thenReturn(1L);
        when(videoRepository.countByUploader_EmailAndVisibility(
                "creator@example.com",
                VideoVisibility.PUBLIC)).thenReturn(1L);
        when(videoRepository.countByUploader_EmailAndVisibility(
                "creator@example.com",
                VideoVisibility.PRIVATE)).thenReturn(0L);
        when(videoRepository.countByUploader_EmailAndVisibility(
                "creator@example.com",
                VideoVisibility.UNLISTED)).thenReturn(0L);
        when(videoRepository.findByUploader_Email("creator@example.com"))
                .thenReturn(List.of(video));
        when(video.getId()).thenReturn(videoId);
        when(video.getTitle()).thenReturn("My video");
        when(video.getViewCount()).thenReturn(50L);
        when(video.getCreatedAt()).thenReturn(Instant.parse(
                "2026-12-23T00:00:00Z"));
        when(videoLikeRepository.countByVideo_Id(videoId)).thenReturn(12L);
        when(commentRepository.countByVideo_Id(videoId)).thenReturn(7L);
        when(subscriptionRepository.countByChannelId(userId)).thenReturn(9L);

        DashboardStatisticResponseDto response =
                service.getMyStatistics(authentication);

        assertEquals(1L, response.totalVideos());
        assertEquals(50L, response.totalViews());
        assertEquals(12L, response.totalLikes());
        assertEquals(7L, response.totalComments());
        assertEquals(9L, response.subscriberCount());
        assertEquals(1, response.videoPerformance().size());
        assertEquals("My video",
                response.videoPerformance().get(0).title());
        assertEquals(1, response.topVideos().size());
        assertEquals("My video", response.topVideos().get(0).title());
    }

    @Test
    void returnsThreeMostViewedVideos() {
        VideoRepository videoRepository = mock(VideoRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        VideoLikeRepository videoLikeRepository =
                mock(VideoLikeRepository.class);
        CommentRepository commentRepository =
                mock(CommentRepository.class);
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);
        DashboardStatisticService service = new DashboardStatisticService(
                videoRepository,
                appUserRepository,
                videoLikeRepository,
                commentRepository,
                subscriptionRepository);

        UUID userId = UUID.randomUUID();
        AppUser user = mock(AppUser.class);
        Authentication authentication = mock(Authentication.class);
        Video video1 = mock(Video.class);
        Video video2 = mock(Video.class);
        Video video3 = mock(Video.class);
        Video video4 = mock(Video.class);

        when(authentication.getName()).thenReturn("creator@example.com");
        when(appUserRepository.findByEmail("creator@example.com"))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);
        when(videoRepository.findByUploader_Email("creator@example.com"))
                .thenReturn(List.of(video1, video2, video3, video4));

        configureVideo(video1, "First", 100L,
                "2026-12-20T00:00:00Z");
        configureVideo(video2, "Second", 90L,
                "2026-12-21T00:00:00Z");
        configureVideo(video3, "Third", 80L,
                "2026-12-22T00:00:00Z");
        configureVideo(video4, "Fourth", 70L,
                "2026-12-23T00:00:00Z");

        DashboardStatisticResponseDto response =
                service.getMyStatistics(authentication);

        assertEquals(3, response.topVideos().size());
        assertEquals("First", response.topVideos().get(0).title());
        assertEquals("Second", response.topVideos().get(1).title());
        assertEquals("Third", response.topVideos().get(2).title());
    }

    private void configureVideo(
            Video video,
            String title,
            long viewCount,
            String createdAt) {
        when(video.getId()).thenReturn(UUID.randomUUID());
        when(video.getTitle()).thenReturn(title);
        when(video.getViewCount()).thenReturn(viewCount);
        when(video.getCreatedAt()).thenReturn(Instant.parse(createdAt));
    }
}
