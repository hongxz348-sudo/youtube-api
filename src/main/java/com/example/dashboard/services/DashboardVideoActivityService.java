package com.example.dashboard.services;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dashboard.dto.DashboardVideoActivityDto;
import com.example.dashboard.dto.DashboardVideoActivityResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoHistory;
import com.example.entity.VideoLike;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoHistoryRepository;
import com.example.repository.VideoLikeRepository;

@Service
public class DashboardVideoActivityService {

    private final AppUserRepository appUserRepository;
    private final VideoLikeRepository videoLikeRepository;
    private final VideoHistoryRepository videoHistoryRepository;

    public DashboardVideoActivityService(
            AppUserRepository appUserRepository,
            VideoLikeRepository videoLikeRepository,
            VideoHistoryRepository videoHistoryRepository) {
        this.appUserRepository = appUserRepository;
        this.videoLikeRepository = videoLikeRepository;
        this.videoHistoryRepository = videoHistoryRepository;
    }

    @Transactional(readOnly = true)
    public DashboardVideoActivityResponseDto getMyActivity(
            Authentication authentication) {
        AppUser user = appUserRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<DashboardVideoActivityDto> likedVideos =
                videoLikeRepository
                        .findByUser_IdOrderByCreatedAtDesc(user.getId())
                        .stream()
                        .map(this::toLikedVideo)
                        .toList();

        List<DashboardVideoActivityDto> watchHistory =
                videoHistoryRepository
                        .findByUser_IdOrderByLastWatchedAtDesc(user.getId())
                        .stream()
                        .map(this::toHistoryVideo)
                        .toList();

        return new DashboardVideoActivityResponseDto(
                likedVideos,
                watchHistory);
    }

    private DashboardVideoActivityDto toLikedVideo(VideoLike like) {
        return toDto(like.getVideo(), like.getCreatedAt());
    }

    private DashboardVideoActivityDto toHistoryVideo(
            VideoHistory history) {
        return toDto(
                history.getVideo(),
                history.getLastWatchedAt());
    }

    private DashboardVideoActivityDto toDto(
            Video video,
            java.time.Instant interactionAt) {
        String thumbnailUrl = video.getThumbnailKey() == null
                ? null
                : "/videos/" + video.getId() + "/thumbnail";
        String videoUrl = video.getStorageKey() == null
                ? null
                : "/videos/" + video.getId() + "/stream";

        return new DashboardVideoActivityDto(
                video.getId(),
                video.getTitle(),
                thumbnailUrl,
                videoUrl,
                video.getUploader().getId(),
                video.getUploader().getUsername(),
                video.getUploader().getProfileKey() == null
                        ? null
                        : "/users/" + video.getUploader().getId()
                                + "/profile",
                interactionAt);
    }
}
