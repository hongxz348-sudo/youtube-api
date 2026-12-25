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

import com.example.entity.Category;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.CategoryRepository;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoStorageService;
import com.example.user.dto.DashboardVideoResponseDto;
import com.example.user.mapper.DashboardVideoMapper;
import com.example.user.services.DashboardVideoService;

class DashboardVideoServiceTest {

    @Test
    void dashboardVideoResponseIncludesCategory() {
        Video video = new Video();
        Category category = new Category();
        category.setName("Music");
        category.setDescription("Music videos");
        video.setCategory(category);

        DashboardVideoResponseDto response =
                new DashboardVideoMapper().toResponse(video);

        assertEquals("Music", response.getCategory().getName());
        assertEquals("Music videos",
                response.getCategory().getDescription());
    }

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
        CategoryRepository categoryRepository =
                mock(CategoryRepository.class);
        DashboardVideoService service = new DashboardVideoService(
                videoRepository,
                appUserRepository,
                videoStorageService,
                thumbnailStorageService,
                dashboardVideoMapper,
                categoryRepository);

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
