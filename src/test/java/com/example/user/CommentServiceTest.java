package com.example.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import com.example.dto.CommentRequestDto;
import com.example.dto.CommentResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Comment;
import com.example.entity.Video;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.VideoRepository;
import com.example.services.CommentService;

class CommentServiceTest {

    @Test
    void createCommentUsesAuthenticatedUserAndVideo() {
        CommentRepository commentRepository = mock(CommentRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        CommentService service = new CommentService(
                commentRepository,
                appUserRepository,
                videoRepository);

        UUID userId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        AppUser user = mock(AppUser.class);
        Video video = mock(Video.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("reader@example.com");
        when(appUserRepository.findByEmail("reader@example.com"))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);
        when(user.getUsername()).thenReturn("reader");
        when(videoRepository.findById(videoId)).thenReturn(Optional.of(video));
        when(video.getId()).thenReturn(videoId);
        when(video.getVisibility()).thenReturn(VideoVisibility.PUBLIC);
        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CommentRequestDto request = new CommentRequestDto();
        request.setVideoId(videoId);
        request.setContent("  useful comment  ");

        CommentResponseDto response = service.createComment(
                request,
                authentication);

        assertEquals("useful comment", response.getContent());
        assertEquals(videoId, response.getVideoId());
        assertEquals(userId, response.getUserId());
    }
}
