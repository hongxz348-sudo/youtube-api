package com.example.user.controllers;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.VideoRequestDto;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;
import com.example.user.dto.DashboardVideoActivityResponseDto;
import com.example.user.dto.DashboardVideoResponseDto;
import com.example.user.services.DashboardVideoActivityService;
import com.example.user.services.DashboardVideoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dashboard/videos")
public class DashboardVideoController {

    final DashboardVideoService dashboardVideoService;
    final DashboardVideoActivityService dashboardVideoActivityService;

    public DashboardVideoController(
            DashboardVideoService dashboardVideoService,
            DashboardVideoActivityService dashboardVideoActivityService) {
        this.dashboardVideoService = dashboardVideoService;
        this.dashboardVideoActivityService = dashboardVideoActivityService;
    }

    @GetMapping("/activity")
    public ResponseEntity<DashboardVideoActivityResponseDto> getMyActivity(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardVideoActivityService.getMyActivity(authentication));
    }


    @GetMapping
    public ResponseEntity<Page<DashboardVideoResponseDto>> getMyVideos(
            Authentication authentication,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VideoVisibility visibility,
            @RequestParam(required = false) VideoStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
        ){
        
            return ResponseEntity.ok(dashboardVideoService.getMyVideos(
                    authentication,
                    keyword,
                    visibility,
                    status,
                    page,
                    size
                )
            );
    }

    @GetMapping("/recent")
    public ResponseEntity<List<DashboardVideoResponseDto>> getRecentVideos(
            Authentication authentication,
            @RequestParam(defaultValue = "6") int limit) {
        return ResponseEntity.ok(
                dashboardVideoService.getRecentVideos(
                        authentication,
                        limit));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DashboardVideoResponseDto> updateVideo(
            @PathVariable UUID id,
            @Valid @RequestPart("request") VideoRequestDto request,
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
