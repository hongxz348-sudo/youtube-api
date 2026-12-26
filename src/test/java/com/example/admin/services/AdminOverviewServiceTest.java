package com.example.admin.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.example.admin.dto.AdminOverviewResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

class AdminOverviewServiceTest {

    private final AppUserRepository appUserRepository =
            mock(AppUserRepository.class);
    private final VideoRepository videoRepository =
            mock(VideoRepository.class);
    private final CommentRepository commentRepository =
            mock(CommentRepository.class);
    private final VideoLikeRepository videoLikeRepository =
            mock(VideoLikeRepository.class);
    private final AdminOverviewService service = new AdminOverviewService(
            appUserRepository,
            videoRepository,
            commentRepository,
            videoLikeRepository);

    @Test
    void buildsOverviewTotalsActivityAndRecentItems() {
        Instant createdAt = Instant.parse("2026-12-26T10:00:00Z");

        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(UUID.randomUUID());
        when(user.getUsername()).thenReturn("Alice");
        when(user.getEmail()).thenReturn("alice@example.com");
        when(user.getProfileKey()).thenReturn("profile.jpg");
        when(user.getCreatedAt()).thenReturn(createdAt);

        AppUser uploader = mock(AppUser.class);
        when(uploader.getUsername()).thenReturn("Alice");

        Video video = mock(Video.class);
        when(video.getId()).thenReturn(UUID.randomUUID());
        when(video.getTitle()).thenReturn("First video");
        when(video.getThumbnailKey()).thenReturn("thumbnail.jpg");
        when(video.getStorageKey()).thenReturn("video.mp4");
        when(video.getViewCount()).thenReturn(42L);
        when(video.getUploader()).thenReturn(uploader);
        when(video.getCreatedAt()).thenReturn(createdAt);

        when(appUserRepository.findAll()).thenReturn(List.of(user));
        when(videoRepository.findAll()).thenReturn(List.of(video));
        when(appUserRepository.count()).thenReturn(1L);
        when(videoRepository.count()).thenReturn(1L);
        when(commentRepository.count()).thenReturn(4L);
        when(videoLikeRepository.count()).thenReturn(7L);
        when(appUserRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));
        when(videoRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(video)));

        AdminOverviewResponseDto response = service.getOverview();

        assertEquals(1L, response.totalUsers());
        assertEquals(1L, response.totalVideos());
        assertEquals(42L, response.totalViews());
        assertEquals(4L, response.comments());
        assertEquals(7L, response.totalLikes());
        assertEquals(1, response.platformActivity().size());
        assertEquals(1L, response.platformActivity().getFirst().users());
        assertEquals(1L, response.platformActivity().getFirst().uploads());
        assertEquals(42L, response.platformActivity().getFirst().views());
        assertEquals("Alice", response.recentUsers().getFirst().username());
        assertEquals(
                "/users/" + user.getId() + "/profile",
                response.recentUsers().getFirst().profileUrl());
        assertEquals("First video", response.recentVideos().getFirst().title());
        assertEquals(
                "/videos/" + video.getId() + "/thumbnail",
                response.recentVideos().getFirst().thumbnailUrl());
        assertEquals(
                "/videos/" + video.getId() + "/stream",
                response.recentVideos().getFirst().videoUrl());
    }
}
