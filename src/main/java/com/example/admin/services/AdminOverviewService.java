package com.example.admin.services;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.admin.dto.AdminOverviewResponseDto;
import com.example.admin.dto.AdminPlatformActivityDto;
import com.example.admin.dto.AdminRecentUserDto;
import com.example.admin.dto.AdminRecentVideoDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

@Service
public class AdminOverviewService {

    private static final int RECENT_ITEM_LIMIT = 5;

    private final AppUserRepository appUserRepository;
    private final VideoRepository videoRepository;
    private final CommentRepository commentRepository;
    private final VideoLikeRepository videoLikeRepository;

    public AdminOverviewService(
            AppUserRepository appUserRepository,
            VideoRepository videoRepository,
            CommentRepository commentRepository,
            VideoLikeRepository videoLikeRepository
        ) {
        this.appUserRepository = appUserRepository;
        this.videoRepository = videoRepository;
        this.commentRepository = commentRepository;
        this.videoLikeRepository = videoLikeRepository;
    }

    public AdminOverviewResponseDto getOverview() {
        List<AppUser> users = appUserRepository.findAll();
        List<Video> videos = videoRepository.findAll();

        long totalViews = videos.stream()
                .mapToLong(video -> video.getViewCount() == null
                        ? 0L
                        : video.getViewCount())
                .sum();

        return new AdminOverviewResponseDto(
                appUserRepository.count(),
                videoRepository.count(),
                totalViews,
                commentRepository.count(),
                videoLikeRepository.count(),
                buildPlatformActivity(users, videos),
                buildRecentUsers(),
                buildRecentVideos());
    }

    private List<AdminPlatformActivityDto> buildPlatformActivity(
            List<AppUser> users,
            List<Video> videos) {
        Map<LocalDate, ActivityAccumulator> activityByDate = new HashMap<>();

        users.forEach(user -> {
            if (user.getCreatedAt() != null) {
                activityByDate
                        .computeIfAbsent(toUtcDate(user.getCreatedAt()), key ->
                                new ActivityAccumulator())
                        .users++;
            }
        });

        videos.forEach(video -> {
            if (video.getCreatedAt() != null) {
                ActivityAccumulator activity = activityByDate
                        .computeIfAbsent(toUtcDate(video.getCreatedAt()), key ->
                                new ActivityAccumulator());
                activity.uploads++;
                activity.views += video.getViewCount() == null
                        ? 0L
                        : video.getViewCount();
            }
        });

        List<AdminPlatformActivityDto> activity = new ArrayList<>();
        activityByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    ActivityAccumulator accumulator = entry.getValue();
                    activity.add(new AdminPlatformActivityDto(
                            entry.getKey(),
                            accumulator.users,
                            accumulator.uploads,
                            accumulator.views));
                });
        return activity;
    }

    private List<AdminRecentUserDto> buildRecentUsers() {
        PageRequest pageable = PageRequest.of(
                0,
                RECENT_ITEM_LIMIT,
                Sort.by("createdAt").descending());

        return appUserRepository.findAll(pageable).getContent().stream()
                .map(user -> new AdminRecentUserDto(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getProfileKey() == null
                                ? null
                                : "/users/" + user.getId() + "/profile",
                        user.getCreatedAt()))
                .toList();
    }

    private List<AdminRecentVideoDto> buildRecentVideos() {
        PageRequest pageable = PageRequest.of(
                0,
                RECENT_ITEM_LIMIT,
                Sort.by("createdAt").descending());

        return videoRepository.findAll(pageable).getContent().stream()
                .map(video -> new AdminRecentVideoDto(
                        video.getId(),
                        video.getTitle(),
                        video.getThumbnailKey() == null
                                ? null
                                : "/videos/" + video.getId() + "/thumbnail",
                        video.getStorageKey() == null
                                ? null
                                : "/videos/" + video.getId() + "/stream",
                        video.getViewCount() == null ? 0L : video.getViewCount(),
                        video.getUploader().getUsername(),
                        video.getCreatedAt()))
                .sorted(Comparator.comparing(
                        AdminRecentVideoDto::createdAt,
                        Comparator.reverseOrder()))
                .toList();
    }

    private LocalDate toUtcDate(java.time.Instant instant) {
        return instant.atZone(ZoneOffset.UTC).toLocalDate();
    }

    private static class ActivityAccumulator {
        private long users;
        private long uploads;
        private long views;
    }
}
