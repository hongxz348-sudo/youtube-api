package com.example.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.dto.VideoResponse;
import com.example.entity.AppUser;
import com.example.entity.Category;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.mapper.VideoMapper;
import com.example.repository.AppUserRepository;
import com.example.repository.CategoryRepository;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoHistoryService;
import com.example.services.VideoMetadataService;
import com.example.services.VideoService;
import com.example.services.VideoStorageService;

class VideoServiceTest {

    @Test
    void searchVideosPassesCategoryFilter() {
        VideoRepository videoRepository = mock(VideoRepository.class);
        VideoStorageService videoStorageService =
                mock(VideoStorageService.class);
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);
        ThumbnailStorageService thumbnailStorageService =
                mock(ThumbnailStorageService.class);
        VideoMetadataService videoMetadataService =
                mock(VideoMetadataService.class);
        VideoHistoryService videoHistoryService =
                mock(VideoHistoryService.class);
        CategoryRepository categoryRepository =
                mock(CategoryRepository.class);
        VideoMapper videoMapper = new VideoMapper();
        VideoService service = new VideoService(
                videoRepository,
                videoStorageService,
                appUserRepository,
                thumbnailStorageService,
                videoMapper,
                videoMetadataService,
                videoHistoryService,
                categoryRepository);

        UUID categoryId = UUID.randomUUID();
        when(videoRepository.searchVideos(
                null,
                categoryId,
                VideoVisibility.PUBLIC,
                VideoStatus.READY,
                org.springframework.data.domain.PageRequest.of(0, 10)))
                .thenReturn(org.springframework.data.domain.Page.empty());

        service.searchVideos(null, categoryId, 0, 10);

        verify(videoRepository).searchVideos(
                null,
                categoryId,
                VideoVisibility.PUBLIC,
                VideoStatus.READY,
                org.springframework.data.domain.PageRequest.of(0, 10));
    }

    @Test
    void getVideoAtomicallyIncrementsViewCount() {
        VideoRepository videoRepository = mock(VideoRepository.class);
        VideoStorageService videoStorageService =
                mock(VideoStorageService.class);
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);
        ThumbnailStorageService thumbnailStorageService =
                mock(ThumbnailStorageService.class);
        VideoMetadataService videoMetadataService =
                mock(VideoMetadataService.class);
        VideoHistoryService videoHistoryService =
                mock(VideoHistoryService.class);
        CategoryRepository categoryRepository =
                mock(CategoryRepository.class);
        VideoMapper videoMapper = new VideoMapper();
        VideoService service = new VideoService(
                videoRepository,
                videoStorageService,
                appUserRepository,
                thumbnailStorageService,
                videoMapper,
                videoMetadataService,
                videoHistoryService,
                categoryRepository);

        UUID videoId = UUID.randomUUID();
        AppUser uploader = mock(AppUser.class);
        Video video = new Video();
        Category category = new Category();
        category.setName("Music");
        category.setDescription("Music videos");
        video.setTitle("Test video");
        video.setVisibility(VideoVisibility.PUBLIC);
        video.setStatus(VideoStatus.READY);
        video.setUploader(uploader);
        video.setViewCount(0L);
        video.setCategory(category);

        when(uploader.getUsername()).thenReturn("uploader");
        when(videoRepository.findById(videoId))
                .thenReturn(Optional.of(video));
        when(videoRepository.incrementViewCount(videoId))
                .thenAnswer(invocation -> {
                    video.setViewCount(1L);
                    return 1;
                });

        VideoResponse response = service.getVideo(videoId, null);

        assertEquals(1L, response.getViewCount());
        assertEquals("Music", response.getCategory().getName());
        verify(videoRepository).incrementViewCount(videoId);
    }
}
