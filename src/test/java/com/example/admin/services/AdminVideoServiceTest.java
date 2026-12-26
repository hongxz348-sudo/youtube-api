package com.example.admin.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.example.admin.dto.AdminVideoResponseDto;
import com.example.admin.dto.AdminVideoVisibilityRequestDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoVisibility;
import com.example.repository.VideoRepository;
import com.example.services.ThumbnailStorageService;
import com.example.services.VideoStorageService;

class AdminVideoServiceTest {

    private final VideoRepository videoRepository =
            mock(VideoRepository.class);
    private final VideoStorageService videoStorageService =
            mock(VideoStorageService.class);
    private final ThumbnailStorageService thumbnailStorageService =
            mock(ThumbnailStorageService.class);
    private final AdminVideoService service = new AdminVideoService(
            videoRepository,
            videoStorageService,
            thumbnailStorageService);

    @Test
    void filtersVideosWithPagination() {
        UUID uploaderId = UUID.randomUUID();
        Instant fromDate = Instant.parse("2026-12-01T00:00:00Z");
        Instant toDate = Instant.parse("2026-12-26T23:59:59Z");
        Video video = mock(Video.class);
        AppUser uploader = mock(AppUser.class);

        when(video.getUploader()).thenReturn(uploader);
        when(video.getDurationSeconds()).thenReturn(125L);
        when(uploader.getId()).thenReturn(uploaderId);
        when(uploader.getUsername()).thenReturn("Alice");
        when(uploader.getEmail()).thenReturn("alice@example.com");
        when(videoRepository.findAdminVideos(
                eq("tutorial"),
                eq("alice"),
                eq(VideoVisibility.PUBLIC),
                eq(fromDate),
                eq(toDate),
                any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(video)));

        AdminVideoResponseDto response = service.getVideos(
                " tutorial ",
                " alice ",
                VideoVisibility.PUBLIC,
                fromDate,
                toDate,
                0,
                10)
                .getContent()
                .getFirst();

        assertEquals(uploaderId, response.uploaderId());
        assertEquals(125L, response.durationSeconds());
    }

    @Test
    void changesVideoVisibility() {
        UUID id = UUID.randomUUID();
        Video video = mock(Video.class);
        AppUser uploader = mock(AppUser.class);

        when(videoRepository.findById(id)).thenReturn(Optional.of(video));
        when(videoRepository.save(video)).thenReturn(video);
        when(video.getUploader()).thenReturn(uploader);
        when(video.getVisibility()).thenReturn(VideoVisibility.PRIVATE);

        AdminVideoResponseDto response = service.changeVisibility(
                id,
                new AdminVideoVisibilityRequestDto(VideoVisibility.PRIVATE));

        verify(video).setVisibility(VideoVisibility.PRIVATE);
        assertEquals(VideoVisibility.PRIVATE, response.visibility());
    }

    @Test
    void deletesVideoAndStorageFiles() throws IOException {
        UUID id = UUID.randomUUID();
        Video video = mock(Video.class);

        when(videoRepository.findById(id)).thenReturn(Optional.of(video));
        when(video.getStorageKey()).thenReturn("video.mp4");
        when(video.getThumbnailKey()).thenReturn("thumbnail.jpg");

        service.deleteVideo(id);

        verify(videoRepository).delete(video);
        verify(videoStorageService).deleteVideo("video.mp4");
        verify(thumbnailStorageService).deleteThumnail("thumbnail.jpg");
    }
}
