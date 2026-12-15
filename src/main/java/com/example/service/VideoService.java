package com.example.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.dto.VideoUpdateRequest;
import com.example.entity.Video;
import com.example.repository.VideoRepository;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public Video createVideo(Video video) {
        return videoRepository.save(video);
    }

    public List<Video> getVideos() {
        return videoRepository.findAll();
    }

    public Video getVideo(UUID id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not founded"));
    }

    public Video updateVideo(UUID id, VideoUpdateRequest updateVideo) {
        Video existingVideo = videoRepository.findById(id).orElseThrow(() -> new RuntimeException("Video not founded"));

        if (updateVideo.getTitle() != null) {
            existingVideo.setTitle(updateVideo.getTitle());
        }
        if (updateVideo.getDescription() != null) {
            existingVideo.setDescription(updateVideo.getDescription());
        }

        if(updateVideo.getVisibility() != null) {
            existingVideo.setVisibility(updateVideo.getVisibility());
        }
        return videoRepository.save(existingVideo);
    }

    public Video replaceVideo(
            UUID id,
            String newStorageKey,
            Long fileSizeBytes,
            String contentType) {
        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        existingVideo.setStorageKey(newStorageKey);
        existingVideo.setFileSizeBytes(fileSizeBytes);
        existingVideo.setContentType(contentType);

        return videoRepository.save(existingVideo);
    }

    public String deleteVideo(UUID id) {
        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        String storageKey = existingVideo.getStorageKey();
        videoRepository.delete(existingVideo);
        return storageKey;
    }

}
