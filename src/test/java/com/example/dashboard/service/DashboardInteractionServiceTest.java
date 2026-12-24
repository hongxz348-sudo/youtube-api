package com.example.dashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import com.example.dashboard.dto.DashboardInteractionsResponseDto;
import com.example.dashboard.services.DashboardInteractionService;
import com.example.entity.AppUser;
import com.example.entity.Comment;
import com.example.entity.Video;
import com.example.entity.VideoLike;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.SubscriptionRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

class DashboardInteractionServiceTest {

    @Test
    void returnsUsersWhoLikedAndCommentedOnMyVideos() {
        VideoRepository videoRepository = mock(VideoRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        VideoLikeRepository videoLikeRepository =
                mock(VideoLikeRepository.class);
        CommentRepository commentRepository =
                mock(CommentRepository.class);
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);
        DashboardInteractionService service =
                new DashboardInteractionService(
                        videoRepository,
                        appUserRepository,
                        videoLikeRepository,
                        commentRepository,
                        subscriptionRepository);

        UUID ownerId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        UUID likerId = UUID.randomUUID();
        UUID commenterId = UUID.randomUUID();
        AppUser owner = mock(AppUser.class);
        AppUser liker = mock(AppUser.class);
        AppUser commenter = mock(AppUser.class);
        Video video = mock(Video.class);
        VideoLike like = mock(VideoLike.class);
        Comment comment = mock(Comment.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(appUserRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(owner));
        when(owner.getEmail()).thenReturn("owner@example.com");
        when(owner.getId()).thenReturn(ownerId);
        when(videoRepository.findByUploader_Email("owner@example.com"))
                .thenReturn(List.of(video));
        when(video.getId()).thenReturn(videoId);
        when(video.getTitle()).thenReturn("My video");
        when(videoLikeRepository.findByVideo_IdOrderByCreatedAtDesc(videoId))
                .thenReturn(List.of(like));
        when(like.getUser()).thenReturn(liker);
        when(like.getVideo()).thenReturn(video);
        when(like.getCreatedAt()).thenReturn(Instant.parse(
                "2026-12-23T01:00:00Z"));
        when(liker.getId()).thenReturn(likerId);
        when(liker.getUsername()).thenReturn("liker");
        when(commentRepository.findByVideo_IdInOrderByCreatedAtDesc(
                List.of(videoId))).thenReturn(List.of(comment));
        when(comment.getUser()).thenReturn(commenter);
        when(comment.getVideo()).thenReturn(video);
        when(comment.getContent()).thenReturn("Great video");
        when(comment.getCreatedAt()).thenReturn(Instant.parse(
                "2026-12-23T02:00:00Z"));
        when(commenter.getId()).thenReturn(commenterId);
        when(commenter.getUsername()).thenReturn("commenter");
        when(subscriptionRepository.findByChannelIdOrderByCreatedAtDesc(
                ownerId)).thenReturn(List.of());

        DashboardInteractionsResponseDto response =
                service.getMyInteractions(authentication);

        assertEquals("liker", response.likes().get(0).username());
        assertEquals("commenter", response.comments().get(0).username());
        assertEquals("Great video", response.comments().get(0).comment());
        assertEquals("My video", response.likes().get(0).videoTitle());
    }
}
