
package com.example.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class VideoStorageService {

    private final Path videoDirectory = Paths.get("uploads", "videos").toAbsolutePath().normalize();

    public VideoStorageService() throws IOException {
        Files.createDirectories(videoDirectory);
    }

    public String saveVideo(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video file cannot be empty.");
        }

        if (file.getSize() > 500L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Video size cannot exceed 500 MB.");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("video/")) {
            throw new IllegalArgumentException(
                    "Only video files are allowed.");
        }

        String originalFilename = file.getOriginalFilename();

        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf("."));

            if (!extension.matches("(?i)\\.(mp4|webm|mov|m4v|avi|mkv)")) {
                throw new IllegalArgumentException(
                        "Unsupported video format.");
            }
        } else {
            throw new IllegalArgumentException(
                    "Video file must have an extension.");
        }

        String filename = UUID.randomUUID() + extension;

        Path destination = videoDirectory.resolve(filename).normalize();

        if (!destination.startsWith(videoDirectory)) {
            throw new IllegalArgumentException("Invalid file path.");
        }

        file.transferTo(destination);

        return filename;
    }

    public void deleteVideo(String storageKey) throws IOException {
        if (storageKey == null || storageKey.isBlank()) {
            return;
        }

        Path videoPath = videoDirectory.resolve(storageKey).normalize();

        if (!videoPath.startsWith(videoDirectory)) {
            throw new IllegalArgumentException("Invalid video path");
        }

        Files.deleteIfExists(videoPath);
    }

    public Resource streamVideo(String storageKey) throws IOException {

        if (storageKey == null || storageKey.isBlank()) {
            throw new IllegalArgumentException("Storage key is required.");
        }

        Path videoPath = videoDirectory.resolve(storageKey).normalize();

        if (!videoPath.startsWith(videoDirectory)) {
            throw new IllegalArgumentException("Invalid video path.");
        }

        if (!Files.exists(videoPath) || !Files.isRegularFile(videoPath)) {
            throw new IllegalArgumentException("Video file not found.");
        }

        return new UrlResource(videoPath.toUri());
    }

    
    public Path getVideoPath(String storageKey) {
        Path videoPath = videoDirectory.resolve(storageKey).normalize();
        if (!videoPath.startsWith(videoDirectory)) {
            throw new IllegalArgumentException("Invalid video path.");
        }
        return videoPath;
    }
}
