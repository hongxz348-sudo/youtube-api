package com.example.services;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.AppUser;
import com.example.entity.Video;
import com.example.entity.VideoHistory;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoHistoryRepository;

@Service
public class VideoHistoryService {

    private final VideoHistoryRepository videoHistoryRepository;
    private final AppUserRepository appUserRepository;

    public VideoHistoryService(
            VideoHistoryRepository videoHistoryRepository,
            AppUserRepository appUserRepository) {
        this.videoHistoryRepository = videoHistoryRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public void record(
            Authentication authentication,
            Video video) {
        if (authentication == null
                || !authentication.isAuthenticated()) {
            return;
        }

        AppUser user = appUserRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return;
        }

        VideoHistory history = videoHistoryRepository
                .findByUser_IdAndVideo_Id(
                        user.getId(),
                        video.getId())
                .orElseGet(VideoHistory::new);

        history.setUser(user);
        history.setVideo(video);
        videoHistoryRepository.save(history);
    }
}
