package com.example.services;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.VideoLikeRequestDto;
import com.example.dto.VideoLikeResponseDto;
import com.example.dto.VideoLikeStatusResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoLike;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoLikeRepository;
import com.example.repository.VideoRepository;

@Service
public class VideoLikeService {

    private final VideoLikeRepository videoLikeRepository;
    private final AppUserRepository appUserRepository;
    private final VideoRepository videoRepository;

    public VideoLikeService(
            VideoLikeRepository videoLikeRepository,
            AppUserRepository appUserRepository,
            VideoRepository videoRepository) {
        this.videoLikeRepository = videoLikeRepository;
        this.appUserRepository = appUserRepository;
        this.videoRepository = videoRepository;
    }

    @Transactional
    public VideoLikeResponseDto createLike(
            VideoLikeRequestDto request,
            Authentication authentication) {
        AppUser user = getCurrentUser(authentication);
        Video video = videoRepository.findById(request.getVideoId())
                .orElseThrow(() -> notFound("Video"));

        if (videoLikeRepository.existsByUser_IdAndVideo_Id(
                user.getId(),
                video.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Already liked");
        }

        VideoLike videoLike = new VideoLike();
        videoLike.setUser(user);
        videoLike.setVideo(video);

        return toResponse(videoLikeRepository.save(videoLike));
    }

    @Transactional(readOnly = true)
    public List<VideoLikeResponseDto> getLikes(Authentication authentication) {
        AppUser user = getCurrentUser(authentication);

        return videoLikeRepository.findByUser_Id(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public VideoLikeStatusResponseDto getStatus(
            UUID videoId,
            Authentication authentication) {
        AppUser user = getCurrentUser(authentication);

        if (!videoRepository.existsById(videoId)) {
            throw notFound("Video");
        }

        return new VideoLikeStatusResponseDto(
                videoLikeRepository.existsByUser_IdAndVideo_Id(
                        user.getId(),
                        videoId),
                videoLikeRepository.countByVideo_Id(videoId));
    }

    @Transactional
    public void deleteLike(
            UUID videoId,
            Authentication authentication) {
        AppUser user = getCurrentUser(authentication);

        VideoLike videoLike = videoLikeRepository
                .findByUser_IdAndVideo_Id(user.getId(), videoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Like not found"));

        videoLikeRepository.delete(videoLike);
    }

    private AppUser getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        return appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));
    }

    private ResponseStatusException notFound(String resource) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                resource + " not found");
    }

    private VideoLikeResponseDto toResponse(VideoLike videoLike) {
        return new VideoLikeResponseDto(
                videoLike.getId(),
                videoLike.getUser().getId(),
                videoLike.getVideo().getId(),
                videoLike.getCreatedAt());
    }
}
