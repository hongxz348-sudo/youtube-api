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
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.mapper.VideoMapper;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoHistoryService;
import com.example.services.VideoMetadataService;
import com.example.services.VideoService;
import com.example.services.VideoStorageService;

class VideoServiceTest {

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
        VideoMapper videoMapper = new VideoMapper();
        VideoService service = new VideoService(
                videoRepository,
                videoStorageService,
                appUserRepository,
                thumbnailStorageService,
                videoMapper,
                videoMetadataService,
                videoHistoryService);

        UUID videoId = UUID.randomUUID();
        AppUser uploader = mock(AppUser.class);
        Video video = new Video();
        video.setTitle("Test video");
        video.setVisibility(VideoVisibility.PUBLIC);
        video.setStatus(VideoStatus.READY);
        video.setUploader(uploader);
        video.setViewCount(0L);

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
        verify(videoRepository).incrementViewCount(videoId);
    }
}
