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
public class ProfileStorageService {
    private final Path thumbnailDirectory = Paths.get("uploads", "profiles").toAbsolutePath().normalize();

    public ProfileStorageService() throws IOException {
        Files.createDirectories(thumbnailDirectory);
    }

    // Save profile to the actul file
    public String saveThumbnail(MultipartFile profile) throws IOException {

        if (profile.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Thumnail size cannot exceed 5 MB.");
        }

        String contentType = profile.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "Only image files are allowed.");
        }

        String originalFilename = profile.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf("."));

            if (!extension.matches("(?i)\\.(png|webp|jpeg|jpg|jfif)")) {
                throw new IllegalArgumentException(
                        "Unsupported image format.");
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
        profile.transferTo(destination);
        return filename;
    }


    // Delete profile from actul file
    public void deleteThumnail(String profileKey) throws IOException {
        if (profileKey == null || profileKey.isBlank()) {
            return;
        }

        Path profilePath = thumbnailDirectory.resolve(profileKey).normalize();
        if (!profilePath.startsWith(thumbnailDirectory)) {
            throw new IllegalArgumentException("Invalid profile path");
        }
        Files.deleteIfExists(profilePath);
    }


    // Load profile from the file
    public Resource loadProfile(String profileKey) throws IOException {

        if (profileKey == null || profileKey.isBlank()) {
            throw new IllegalArgumentException("Storage key is required.");
        }

        Path profilePart = thumbnailDirectory.resolve(profileKey).normalize();

        if (!profilePart.startsWith(thumbnailDirectory)) {
            throw new IllegalArgumentException("Invalid thumbnail path.");
        }

        if (!Files.exists(profilePart) || !Files.isRegularFile(profilePart)) {
            throw new IllegalArgumentException("Thumnail file not found.");
        }
        return new UrlResource(profilePart.toUri());
    }
}
