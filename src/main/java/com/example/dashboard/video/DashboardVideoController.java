package com.example.dashboard.video;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.dashboard.video.dto.DashboardVideoResponseDto;
import com.example.dto.VideoRequestDto;

@RestController
@RequestMapping("/api/dashboard/videos")
public class DashboardVideoController {

    final DashboardVideoService dashboardVideoService;

    public DashboardVideoController(DashboardVideoService dashboardVideoService) {
        this.dashboardVideoService = dashboardVideoService;
    }

    @GetMapping
    public ResponseEntity<List<DashboardVideoResponseDto>> getMyVideos(Authentication authentication) {
        return ResponseEntity.ok(dashboardVideoService.getMyVideos(authentication));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DashboardVideoResponseDto> updateVideo(
            @PathVariable UUID id,
            @RequestPart("request") VideoRequestDto request,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile,
            @RequestPart(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
            Authentication authentication) throws IOException {

        DashboardVideoResponseDto video = dashboardVideoService.updateVideo(
                id, request, videoFile, thumbnailFile, authentication);

        return ResponseEntity.ok(video);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(
            @PathVariable UUID id,
            Authentication authentication) throws IOException {

        dashboardVideoService.deleteVideo(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
