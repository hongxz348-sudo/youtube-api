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
public class ThumbnailStorageService {
    private final Path thumbnailDirectory = Paths.get("uploads", "thumbnails").toAbsolutePath().normalize();

    public ThumbnailStorageService() throws IOException {
        Files.createDirectories(thumbnailDirectory);
    }

    // Save thumnail to the actul file
    public String saveThumbnail(MultipartFile thumnail) throws IOException {

        if (thumnail.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Thumnail size cannot exceed 5 MB.");
        }

        String contentType = thumnail.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "Only thumbnail files are allowed.");
        }

        String originalFilename = thumnail.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf("."));

            if (!extension.matches("(?i)\\.(png|webp|jpeg|jpg|jfif)")) {
                throw new IllegalArgumentException(
                        "Unsupported thumnail format.");
            }
        } else {
            throw new IllegalArgumentException(
                    "Thumnail file must have an extension.");
        }

        String filename = UUID.randomUUID() + extension;

        Path destination = thumbnailDirectory.resolve(filename).normalize();

        if (!destination.startsWith(thumbnailDirectory)) {
            throw new IllegalArgumentException("Invalid file path.");
        }
        thumnail.transferTo(destination);
        return filename;
    }

    public void deleteThumnail(String thumbnailKey) throws IOException {
        if (thumbnailKey == null || thumbnailKey.isBlank()) {
            return;
        }
        Path thumnailPath = thumbnailDirectory.resolve(thumbnailKey).normalize();
        if (!thumnailPath.startsWith(thumbnailDirectory)) {
            throw new IllegalArgumentException("Invalid thumbnail path");
        }
        Files.deleteIfExists(thumnailPath);
    }

    public Resource streamThumbnail(String thumbnailKey) throws IOException {

        if (thumbnailKey == null || thumbnailKey.isBlank()) {
            throw new IllegalArgumentException("Storage key is required.");
        }

        Path thumnailPart = thumbnailDirectory.resolve(thumbnailKey).normalize();

        if (!thumnailPart.startsWith(thumbnailDirectory)) {
            throw new IllegalArgumentException("Invalid thumbnail path.");
        }

        if (!Files.exists(thumnailPart) || !Files.isRegularFile(thumnailPart)) {
            throw new IllegalArgumentException("Thumnail file not found.");
        }
        return new UrlResource (thumnailPart.toUri());
    }
}
