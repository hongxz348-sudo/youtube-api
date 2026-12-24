package com.example.dashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.example.dashboard.dto.ReportFileDto;
import com.example.dashboard.export.CsvReportExporter;
import com.example.dashboard.reports.ReportFormat;
import com.example.dashboard.reports.ReportType;
import com.example.dashboard.services.DashboardReportService;
import com.example.dashboard.services.ReportPeriodResolver;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.SubscriptionRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

class DashboardReportServiceTest {

    @Test
    void generatesChannelPerformanceCsvForAuthenticatedCreator() {
        ReportTestContext context = createContext();
        DashboardReportService service = context.service();
        AppUserRepository appUserRepository =
                context.appUserRepository();
        VideoRepository videoRepository = context.videoRepository();
        VideoLikeRepository videoLikeRepository =
                context.videoLikeRepository();
        CommentRepository commentRepository =
                context.commentRepository();
        SubscriptionRepository subscriptionRepository =
                context.subscriptionRepository();

        UUID creatorId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        AppUser creator = mock(AppUser.class);
        Video video = mock(Video.class);
        Authentication authentication = mock(Authentication.class);
        LocalDate startDate = LocalDate.parse("2026-12-01");
        LocalDate endDate = LocalDate.parse("2026-12-24");
        Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant();
        Instant endInstant = endDate.atTime(LocalTime.MAX)
                .atZone(ZoneOffset.UTC)
                .toInstant();

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("creator@example.com");
        when(appUserRepository.findByEmail("creator@example.com"))
                .thenReturn(Optional.of(creator));
        when(creator.getId()).thenReturn(creatorId);
        when(creator.getUsername()).thenReturn("creator");
        when(creator.getEmail()).thenReturn("creator@example.com");
        when(videoRepository.findReportVideos(
                "creator@example.com",
                startInstant,
                endInstant)).thenReturn(List.of(video));
        when(video.getId()).thenReturn(videoId);
        when(video.getViewCount()).thenReturn(50L);
        when(videoLikeRepository.countReportLikes(
                "creator@example.com",
                startInstant,
                endInstant)).thenReturn(12L);
        when(commentRepository.countReportComments(
                "creator@example.com",
                startInstant,
                endInstant)).thenReturn(7L);
        when(subscriptionRepository.countReportSubscribers(
                creatorId,
                startInstant,
                endInstant)).thenReturn(9L);

        ReportFileDto response = service.generateReport(
                ReportType.CHANNEL_PERFORMANCE,
                ReportFormat.CSV,
                "CUSTOM",
                startDate,
                endDate,
                authentication);

        String csv = new String(response.content(), StandardCharsets.UTF_8);
        assertTrue(csv.contains("Channel Performance Report"));
        assertTrue(csv.contains("creator@example.com"));
        assertTrue(csv.contains("50"));
        assertTrue(csv.contains("12"));
        assertTrue(csv.contains("7"));
        assertTrue(csv.contains("9"));
        assertTrue(response.filename().endsWith(".csv"));
    }

    @Test
    void generatesVideoCsvWithEscapedTitle() {
        ReportTestContext context = createContext();
        DashboardReportService service = context.service();
        AppUserRepository appUserRepository =
                context.appUserRepository();
        VideoRepository videoRepository = context.videoRepository();
        VideoLikeRepository videoLikeRepository =
                context.videoLikeRepository();
        CommentRepository commentRepository =
                context.commentRepository();

        UUID videoId = UUID.randomUUID();
        AppUser creator = mock(AppUser.class);
        Video video = mock(Video.class);
        Authentication authentication = mock(Authentication.class);
        LocalDate startDate = LocalDate.parse("2026-12-01");
        LocalDate endDate = LocalDate.parse("2026-12-24");
        Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant();
        Instant endInstant = endDate.atTime(LocalTime.MAX)
                .atZone(ZoneOffset.UTC)
                .toInstant();

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("creator@example.com");
        when(appUserRepository.findByEmail("creator@example.com"))
                .thenReturn(Optional.of(creator));
        when(creator.getEmail()).thenReturn("creator@example.com");
        when(videoRepository.findReportVideos(
                "creator@example.com",
                startInstant,
                endInstant)).thenReturn(List.of(video));
        when(video.getId()).thenReturn(videoId);
        when(video.getTitle()).thenReturn("Video, \"special\"");
        when(video.getCreatedAt()).thenReturn(
                Instant.parse("2026-12-10T10:00:00Z"));
        when(video.getVisibility()).thenReturn(VideoVisibility.PUBLIC);
        when(video.getStatus()).thenReturn(VideoStatus.READY);
        when(video.getViewCount()).thenReturn(25L);
        when(videoLikeRepository.countByVideo_Id(videoId)).thenReturn(4L);
        when(commentRepository.countByVideo_Id(videoId)).thenReturn(3L);

        ReportFileDto response = service.generateReport(
                ReportType.VIDEO,
                ReportFormat.CSV,
                "CUSTOM",
                startDate,
                endDate,
                authentication);

        String csv = new String(response.content(), StandardCharsets.UTF_8);
        assertTrue(csv.contains("\"Video, \"\"special\"\"\""));
        assertTrue(csv.contains("PUBLIC"));
        assertTrue(csv.contains("READY"));
    }

    @Test
    void rejectsInvalidCustomDateRange() {
        ReportTestContext context = createContext();
        DashboardReportService service = context.service();
        Authentication authentication = mock(Authentication.class);
        AppUser creator = mock(AppUser.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("creator@example.com");
        when(context.appUserRepository().findByEmail(
                "creator@example.com"))
                .thenReturn(Optional.of(creator));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.generateReport(
                        ReportType.VIDEO,
                        ReportFormat.CSV,
                        "CUSTOM",
                        LocalDate.parse("2026-12-24"),
                        LocalDate.parse("2026-12-01"),
                        authentication));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rejectsUnsupportedExportFormat() {
        DashboardReportService service = createContext().service();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.generateReport(
                        ReportType.VIDEO,
                        ReportFormat.EXCEL,
                        "ALL_TIME",
                        null,
                        null,
                        mock(Authentication.class)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void returnsInternalServerErrorForDatabaseFailure() {
        ReportTestContext context = createContext();
        DashboardReportService service = context.service();
        Authentication authentication = mock(Authentication.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("creator@example.com");
        when(context.appUserRepository().findByEmail(
                "creator@example.com"))
                .thenThrow(new DataAccessResourceFailureException(
                        "Database unavailable"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.generateReport(
                        ReportType.VIDEO,
                        ReportFormat.CSV,
                        "ALL_TIME",
                        null,
                        null,
                        authentication));

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exception.getStatusCode());
    }

    private ReportTestContext createContext() {
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        VideoLikeRepository videoLikeRepository =
                mock(VideoLikeRepository.class);
        CommentRepository commentRepository =
                mock(CommentRepository.class);
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);

        DashboardReportService service = new DashboardReportService(
                appUserRepository,
                videoRepository,
                videoLikeRepository,
                commentRepository,
                subscriptionRepository,
                new ReportPeriodResolver(),
                new CsvReportExporter());

        return new ReportTestContext(
                service,
                appUserRepository,
                videoRepository,
                videoLikeRepository,
                commentRepository,
                subscriptionRepository);
    }

    private record ReportTestContext(
        DashboardReportService service,
        AppUserRepository appUserRepository,
        VideoRepository videoRepository,
        VideoLikeRepository videoLikeRepository,
        CommentRepository commentRepository,
        SubscriptionRepository subscriptionRepository
    ) {
    }
}
