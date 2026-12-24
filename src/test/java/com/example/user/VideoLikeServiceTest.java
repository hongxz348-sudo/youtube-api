package com.example.user;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.VideoLikeRequestDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;
import com.example.services.VideoLikeService;

class VideoLikeServiceTest {

    @Test
    void createLikeRejectsDuplicate() {
        VideoLikeRepository videoLikeRepository =
                mock(VideoLikeRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        VideoLikeService service = new VideoLikeService(
                videoLikeRepository,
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
        when(videoRepository.findById(videoId)).thenReturn(Optional.of(video));
        when(video.getId()).thenReturn(videoId);
        when(videoLikeRepository.existsByUser_IdAndVideo_Id(
                userId,
                videoId)).thenReturn(true);

        VideoLikeRequestDto request = new VideoLikeRequestDto();
        request.setVideoId(videoId);

        assertThrows(
                ResponseStatusException.class,
                () -> service.createLike(request, authentication));
    }
}
