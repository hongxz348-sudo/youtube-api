package com.example.dashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.Authentication;

import com.example.dashboard.dto.DashboardVideoResponseDto;
import com.example.dashboard.mapper.DashboardVideoMapper;
import com.example.dashboard.services.DashboardVideoService;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoStorageService;

class DashboardVideoServiceTest {

    @Test
    void recentVideosUseAuthenticatedUsersEmail() {
        VideoRepository videoRepository = mock(VideoRepository.class);
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);
        VideoStorageService videoStorageService =
                mock(VideoStorageService.class);
        ThumbnailStorageService thumbnailStorageService =
                mock(ThumbnailStorageService.class);
        DashboardVideoMapper dashboardVideoMapper =
                mock(DashboardVideoMapper.class);
        DashboardVideoService service = new DashboardVideoService(
                videoRepository,
                appUserRepository,
                videoStorageService,
                thumbnailStorageService,
                dashboardVideoMapper);

        UUID videoId = UUID.randomUUID();
        Video video = mock(Video.class);
        Authentication authentication = mock(Authentication.class);
        DashboardVideoResponseDto responseDto =
                mock(DashboardVideoResponseDto.class);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(videoRepository.findByUploader_EmailOrderByCreatedAtDesc(
                eq("owner@example.com"),
                any())).thenReturn(
                        new PageImpl<>(List.of(video)));
        when(dashboardVideoMapper.toResponse(video))
                .thenReturn(responseDto);
        when(responseDto.getId()).thenReturn(videoId);

        List<DashboardVideoResponseDto> response =
                service.getRecentVideos(authentication, 5);

        assertEquals(1, response.size());
        assertEquals(videoId, response.get(0).getId());
    }
}
