package com.example.dashboard.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.dashboard.dto.ChannelPerformanceReportDto;
import com.example.dashboard.dto.ReportDateRange;
import com.example.dashboard.dto.ReportFileDto;
import com.example.dashboard.dto.VideoReportDto;
import com.example.dashboard.export.CsvReportExporter;
import com.example.dashboard.reports.ReportFormat;
import com.example.dashboard.reports.ReportPeriod;
import com.example.dashboard.reports.ReportType;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.SubscriptionRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

@Service
public class DashboardReportService {

    private final AppUserRepository appUserRepository;
    private final VideoRepository videoRepository;
    private final VideoLikeRepository videoLikeRepository;
    private final CommentRepository commentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ReportPeriodResolver reportPeriodResolver;
    private final CsvReportExporter csvReportExporter;

    public DashboardReportService(
            AppUserRepository appUserRepository,
            VideoRepository videoRepository,
            VideoLikeRepository videoLikeRepository,
            CommentRepository commentRepository,
            SubscriptionRepository subscriptionRepository,
            ReportPeriodResolver reportPeriodResolver,
            CsvReportExporter csvReportExporter) {
        this.appUserRepository = appUserRepository;
        this.videoRepository = videoRepository;
        this.videoLikeRepository = videoLikeRepository;
        this.commentRepository = commentRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.reportPeriodResolver = reportPeriodResolver;
        this.csvReportExporter = csvReportExporter;
    }

    @Transactional(readOnly = true)
    public ReportFileDto generateReport(
            ReportType type,
            ReportFormat format,
            String period,
            LocalDate startDate,
            LocalDate endDate,
            Authentication authentication) {
        try {
            validateRequest(type, format);

            AppUser creator = getCurrentUser(authentication);
            ReportDateRange dateRange =
                    reportPeriodResolver.resolve(
                            parsePeriod(period),
                            startDate,
                            endDate);

            return switch (type) {
                case CHANNEL_PERFORMANCE ->
                        generateChannelPerformance(creator, dateRange);
                case VIDEO ->
                        generateVideoReport(creator, dateRange);
            };
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to generate report due to database error",
                    exception);
        }
    }

    private ReportFileDto generateChannelPerformance(
            AppUser creator,
            ReportDateRange dateRange) {
        List<Video> videos = videoRepository.findReportVideos(
                creator.getEmail(),
                dateRange.startInstant(),
                dateRange.endInstant());

        long totalViews = videos.stream()
                .map(Video::getViewCount)
                .mapToLong(viewCount ->
                        viewCount == null ? 0L : viewCount)
                .sum();

        ChannelPerformanceReportDto report =
                new ChannelPerformanceReportDto(
                        creator.getUsername(),
                        creator.getEmail(),
                        dateRange.period(),
                        dateRange.startDate(),
                        dateRange.endDate(),
                        videos.size(),
                        totalViews,
                        videoLikeRepository.countReportLikes(
                                creator.getEmail(),
                                dateRange.startInstant(),
                                dateRange.endInstant()),
                        commentRepository.countReportComments(
                                creator.getEmail(),
                                dateRange.startInstant(),
                                dateRange.endInstant()),
                        subscriptionRepository.countReportSubscribers(
                                creator.getId(),
                                dateRange.startInstant(),
                                dateRange.endInstant()));

        return new ReportFileDto(
                csvReportExporter.exportChannelPerformance(report),
                "streamhub-channel-performance-report-"
                        + LocalDate.now()
                        + ".csv");
    }

    private ReportFileDto generateVideoReport(
            AppUser creator,
            ReportDateRange dateRange) {
        List<Video> videos = videoRepository.findReportVideos(
                creator.getEmail(),
                dateRange.startInstant(),
                dateRange.endInstant());

        if (videos.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No video report data available");
        }

        List<VideoReportDto> reportVideos = videos.stream()
                .map(video -> new VideoReportDto(
                        video.getId(),
                        video.getTitle(),
                        video.getCreatedAt(),
                        video.getVisibility(),
                        video.getStatus(),
                        video.getViewCount() == null
                                ? 0L
                                : video.getViewCount(),
                        videoLikeRepository.countByVideo_Id(video.getId()),
                        commentRepository.countByVideo_Id(video.getId())))
                .toList();

        String startDate = dateRange.startDate() == null
                ? ""
                : dateRange.startDate().toString();
        String endDate = dateRange.endDate() == null
                ? ""
                : dateRange.endDate().toString();

        return new ReportFileDto(
                csvReportExporter.exportVideos(
                        reportVideos,
                        dateRange.period().getRequestName(),
                        startDate,
                        endDate),
                "streamhub-video-report-" + LocalDate.now() + ".csv");
    }

    private void validateRequest(
            ReportType type,
            ReportFormat format) {
        if (type == null) {
            throw badRequest("Report type is required");
        }

        if (format == null) {
            throw badRequest("Report format is required");
        }

        if (format != ReportFormat.CSV) {
            throw badRequest(
                    format + " format is not implemented; use CSV");
        }
    }

    private ReportPeriod parsePeriod(String period) {
        if (period == null || period.isBlank()) {
            return null;
        }

        return switch (period) {
            case "7_DAYS" -> ReportPeriod.DAYS_7;
            case "30_DAYS" -> ReportPeriod.DAYS_30;
            case "90_DAYS" -> ReportPeriod.DAYS_90;
            case "ALL_TIME" -> ReportPeriod.ALL_TIME;
            case "CUSTOM" -> ReportPeriod.CUSTOM;
            default -> throw badRequest(
                    "Unsupported report period: " + period);
        };
    }

    private AppUser getCurrentUser(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        return appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message);
    }
}
