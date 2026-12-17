package com.example.service;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoResponse;
import com.example.dto.VideoUpdateRequest;
import com.example.dto.VideoUploadRequestDto;
import com.example.entity.Video;
import com.example.repository.VideoRepository;

import jakarta.transaction.Transactional;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoStorageService videoStorageService;

    public VideoService(VideoRepository videoRepository, VideoStorageService videoStorageService) {
        this.videoRepository = videoRepository;
        this.videoStorageService = videoStorageService;
    }

    public VideoResponse uploadVideo(VideoUploadRequestDto request, MultipartFile videoFile) throws IOException {

        String storageKey = videoStorageService.saveVideo(videoFile);

        Video video = new Video();
        video.setTitle(request.getTitle());
        video.setDescription(request.getDescription());
        video.setVisibility(request.getVisibility());
        video.setStorageKey(storageKey);
        video.setFileSizeBytes(videoFile.getSize());
        video.setContentType(videoFile.getContentType());

        Video savedVideo = videoRepository.save(video);

        return new VideoResponse(
                savedVideo.getId(),
                savedVideo.getTitle(),
                savedVideo.getDescription(),
                "/api/videos/" + savedVideo.getId() + "/thumbnail",
                "/api/videos/" + savedVideo.getId() + "/stream",
                savedVideo.getStatus(),
                savedVideo.getVisibility(),
                savedVideo.getCreatedAt());

    }

    public List<VideoResponse> getVideos() {
        return videoRepository.findAll()
                .stream()
                .map(video -> new VideoResponse(
                        video.getId(),
                        video.getTitle(),
                        video.getDescription(),
                        "/api/videos/" + video.getId() + "/thumbnail",
                        "/api/videos/" + video.getId() + "/stream",
                        video.getStatus(),
                        video.getVisibility(),
                        video.getCreatedAt()))
                .toList();
    }

    public VideoResponse getVideo(UUID id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not founded"));

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                "/api/videos/" + video.getId() + "/thumbnail",
                "/api/videos/" + video.getId() + "/stream",
                video.getStatus(),
                video.getVisibility(),
                video.getCreatedAt());
    }

    public VideoResponse updateVideo(UUID id, VideoUpdateRequest request) {

        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        if (request.getTitle() != null) {
            existingVideo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            existingVideo.setDescription(request.getDescription());
        }
        if (request.getVisibility() != null) {
            existingVideo.setVisibility(request.getVisibility());
        }

        Video updatedVideo = videoRepository.save(existingVideo);

        return new VideoResponse(
                updatedVideo.getId(),
                updatedVideo.getTitle(),
                updatedVideo.getDescription(),
                "/api/videos/" + updatedVideo.getId() + "/thumbnail",
                "/api/videos/" + updatedVideo.getId() + "/stream",
                updatedVideo.getStatus(),
                updatedVideo.getVisibility(),
                updatedVideo.getCreatedAt());
    }

    public VideoResponse replaceVideo(UUID id, MultipartFile videoFile) throws IOException {

        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        String oldStorageKey = existingVideo.getStorageKey();
        String newStorageKey = videoStorageService.saveVideo(videoFile);
        try {
            existingVideo.setStorageKey(newStorageKey);
            existingVideo.setFileSizeBytes(videoFile.getSize());
            existingVideo.setContentType(videoFile.getContentType());

            Video updatedVideo = videoRepository.save(existingVideo);

            if (oldStorageKey != null && !oldStorageKey.equals(newStorageKey)) {
                videoStorageService.deleteVideo(oldStorageKey);
            }
            return new VideoResponse(
                    updatedVideo.getId(),
                    updatedVideo.getTitle(),
                    updatedVideo.getDescription(),
                    "/api/videos/" + updatedVideo.getId() + "/thumbnail",
                    "/api/videos/" + updatedVideo.getId() + "/stream",
                    updatedVideo.getStatus(),
                    updatedVideo.getVisibility(),
                    updatedVideo.getCreatedAt());
        } catch (RuntimeException e) {
            videoStorageService.deleteVideo(newStorageKey);
            throw e;
        }
    }

    @Transactional
    public void deleteVideo(UUID id) throws IOException {
        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        String storageKey = existingVideo.getStorageKey();

        videoRepository.delete(existingVideo);
        videoRepository.flush();

        videoStorageService.deleteVideo(storageKey);
    }


    // Video Streaming
    public Resource streamVideo(UUID id) throws IOException{
        Video video = videoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Video not found"));

        return videoStorageService.streamVideo(video.getStorageKey());
    }


}
