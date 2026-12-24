package com.example.dashboard.services;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dashboard.dto.DashboardInteractionUserDto;
import com.example.dashboard.dto.DashboardInteractionsResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Comment;
import com.example.entity.Subscription;
import com.example.entity.Video;
import com.example.entity.VideoLike;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.SubscriptionRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

@Service
public class DashboardInteractionService {

    private final VideoRepository videoRepository;
    private final AppUserRepository appUserRepository;
    private final VideoLikeRepository videoLikeRepository;
    private final CommentRepository commentRepository;
    private final SubscriptionRepository subscriptionRepository;

    public DashboardInteractionService(
            VideoRepository videoRepository,
            AppUserRepository appUserRepository,
            VideoLikeRepository videoLikeRepository,
            CommentRepository commentRepository,
            SubscriptionRepository subscriptionRepository) {
        this.videoRepository = videoRepository;
        this.appUserRepository = appUserRepository;
        this.videoLikeRepository = videoLikeRepository;
        this.commentRepository = commentRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional(readOnly = true)
    public DashboardInteractionsResponseDto getMyInteractions(
            Authentication authentication) {
        AppUser currentUser = appUserRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Video> videos = videoRepository.findByUploader_Email(
                currentUser.getEmail());

        if (videos.isEmpty()) {
            return new DashboardInteractionsResponseDto(
                    List.of(),
                    List.of(),
                    subscriptions(currentUser.getId()));
        }

        List<UUID> videoIds = videos.stream()
                .map(Video::getId)
                .toList();

        Map<UUID, Video> videosById = videos.stream()
                .collect(Collectors.toMap(Video::getId, Function.identity()));

        List<VideoLike> likes = videoIds.stream()
                .flatMap(videoId -> videoLikeRepository
                        .findByVideo_IdOrderByCreatedAtDesc(videoId)
                        .stream())
                .toList();

        List<Comment> comments = commentRepository
                .findByVideo_IdInOrderByCreatedAtDesc(videoIds);

        List<DashboardInteractionUserDto> likeDtos = likes.stream()
                .map(like -> toDto(
                        like.getUser(),
                        videosById.get(like.getVideo().getId()),
                        null,
                        like.getCreatedAt()))
                .toList();

        List<DashboardInteractionUserDto> commentDtos = comments.stream()
                .map(comment -> toDto(
                        comment.getUser(),
                        videosById.get(comment.getVideo().getId()),
                        comment.getContent(),
                        comment.getCreatedAt()))
                .toList();

        return new DashboardInteractionsResponseDto(
                likeDtos,
                commentDtos,
                subscriptions(currentUser.getId()));
    }

    private List<DashboardInteractionUserDto> subscriptions(UUID channelId) {
        List<Subscription> subscriptions = subscriptionRepository
                .findByChannelIdOrderByCreatedAtDesc(channelId);

        Map<UUID, AppUser> usersById = appUserRepository.findAllById(
                        subscriptions.stream()
                                .map(Subscription::getSubscriberId)
                                .toList())
                .stream()
                .collect(Collectors.toMap(AppUser::getId, Function.identity()));

        return subscriptions.stream()
                .map(subscription -> {
                    AppUser subscriber = usersById.get(
                            subscription.getSubscriberId());

                    if (subscriber == null) {
                        return null;
                    }

                    return toDto(
                            subscriber,
                            null,
                            null,
                            subscription.getCreatedAt());
                })
                .filter(dto -> dto != null)
                .toList();
    }

    private DashboardInteractionUserDto toDto(
            AppUser user,
            Video video,
            String comment,
            java.time.Instant createdAt) {
        String profileUrl = user.getProfileKey() == null
                ? null
                : "/users/" + user.getId() + "/profile";

        return new DashboardInteractionUserDto(
                user.getId(),
                user.getUsername(),
                profileUrl,
                video == null ? null : video.getId(),
                video == null ? null : video.getTitle(),
                comment,
                createdAt);
    }
}
