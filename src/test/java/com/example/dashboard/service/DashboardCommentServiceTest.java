package com.example.dashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.example.dashboard.dto.DashboardCommentReplyRequestDto;
import com.example.dashboard.services.DashboardCommentService;
import com.example.dto.CommentResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Comment;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;

class DashboardCommentServiceTest {

    @Test
    void replyCreatesOwnerCommentOnOwnedVideo() {
        CommentRepository commentRepository = mock(CommentRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        DashboardCommentService service = new DashboardCommentService(
                commentRepository,
                appUserRepository);

        UUID commentId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        AppUser owner = mock(AppUser.class);
        AppUser uploader = mock(AppUser.class);
        Video video = mock(Video.class);
        Comment parent = mock(Comment.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(parent));
        when(parent.getVideo()).thenReturn(video);
        when(video.getUploader()).thenReturn(uploader);
        when(uploader.getEmail()).thenReturn("owner@example.com");
        when(parent.getParentComment()).thenReturn(null);
        when(appUserRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(owner));
        when(owner.getId()).thenReturn(ownerId);
        when(owner.getUsername()).thenReturn("owner");
        when(video.getId()).thenReturn(videoId);
        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DashboardCommentReplyRequestDto request =
                new DashboardCommentReplyRequestDto();
        request.setContent("  Thanks for commenting  ");

        CommentResponseDto response = service.replyToComment(
                commentId,
                request,
                authentication);

        assertEquals("Thanks for commenting", response.getContent());
        assertEquals(videoId, response.getVideoId());
        assertEquals(ownerId, response.getUserId());
    }

    @Test
    void replyRejectsCommentOnAnotherUsersVideo() {
        CommentRepository commentRepository = mock(CommentRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        DashboardCommentService service = new DashboardCommentService(
                commentRepository,
                appUserRepository);

        UUID commentId = UUID.randomUUID();
        AppUser uploader = mock(AppUser.class);
        Video video = mock(Video.class);
        Comment parent = mock(Comment.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(parent));
        when(parent.getVideo()).thenReturn(video);
        when(video.getUploader()).thenReturn(uploader);
        when(uploader.getEmail()).thenReturn("someone-else@example.com");

        DashboardCommentReplyRequestDto request =
                new DashboardCommentReplyRequestDto();
        request.setContent("Not allowed");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.replyToComment(
                        commentId,
                        request,
                        authentication));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void deleteRemovesRepliesBeforeParentComment() {
        CommentRepository commentRepository = mock(CommentRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        DashboardCommentService service = new DashboardCommentService(
                commentRepository,
                appUserRepository);

        UUID commentId = UUID.randomUUID();
        AppUser uploader = mock(AppUser.class);
        Video video = mock(Video.class);
        Comment comment = mock(Comment.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(comment));
        when(comment.getVideo()).thenReturn(video);
        when(video.getUploader()).thenReturn(uploader);
        when(uploader.getEmail()).thenReturn("owner@example.com");
        when(comment.getParentComment()).thenReturn(null);
        when(comment.getId()).thenReturn(commentId);

        service.deleteComment(commentId, authentication);

        verify(commentRepository).deleteByParentComment_Id(commentId);
        verify(commentRepository).delete(comment);
    }
}
