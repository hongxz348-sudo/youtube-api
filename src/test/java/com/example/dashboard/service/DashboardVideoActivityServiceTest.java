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

import com.example.dashboard.dto.DashboardVideoActivityResponseDto;
import com.example.dashboard.services.DashboardVideoActivityService;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoHistory;
import com.example.entity.VideoLike;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoHistoryRepository;
import com.example.repository.VideoLikeRepository;

class DashboardVideoActivityServiceTest {

    @Test
    void returnsLikedVideosAndWatchHistory() {
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        VideoLikeRepository videoLikeRepository =
                mock(VideoLikeRepository.class);
        VideoHistoryRepository videoHistoryRepository =
                mock(VideoHistoryRepository.class);
        DashboardVideoActivityService service =
                new DashboardVideoActivityService(
                        appUserRepository,
                        videoLikeRepository,
                        videoHistoryRepository);

        UUID userId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        UUID channelId = UUID.randomUUID();
        AppUser user = mock(AppUser.class);
        Video video = mock(Video.class);
        VideoLike like = mock(VideoLike.class);
        VideoHistory history = mock(VideoHistory.class);
        AppUser channel = mock(AppUser.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("viewer@example.com");
        when(appUserRepository.findByEmail("viewer@example.com"))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);
        when(videoLikeRepository.findByUser_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(like));
        when(like.getVideo()).thenReturn(video);
        when(like.getCreatedAt()).thenReturn(Instant.parse(
                "2026-12-23T10:00:00Z"));
        when(videoHistoryRepository
                .findByUser_IdOrderByLastWatchedAtDesc(userId))
                .thenReturn(List.of(history));
        when(history.getVideo()).thenReturn(video);
        when(history.getLastWatchedAt()).thenReturn(Instant.parse(
                "2026-12-23T11:00:00Z"));
        when(video.getId()).thenReturn(videoId);
        when(video.getTitle()).thenReturn("A video");
        when(video.getUploader()).thenReturn(channel);
        when(channel.getId()).thenReturn(channelId);
        when(channel.getUsername()).thenReturn("Channel");
        when(channel.getProfileKey()).thenReturn("profile-key");

        DashboardVideoActivityResponseDto response =
                service.getMyActivity(authentication);

        assertEquals(1, response.likedVideos().size());
        assertEquals(1, response.watchHistory().size());
        assertEquals("A video", response.likedVideos().get(0).title());
        assertEquals("A video", response.watchHistory().get(0).title());
        assertEquals(channelId, response.likedVideos().get(0).channelId());
        assertEquals("Channel",
                response.likedVideos().get(0).channelName());
        assertEquals("/users/" + channelId + "/profile",
                response.likedVideos().get(0).channelProfileUrl());
    }
}
