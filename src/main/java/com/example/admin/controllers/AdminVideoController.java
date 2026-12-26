package com.example.admin.controllers;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.admin.dto.AdminVideoResponseDto;
import com.example.admin.dto.AdminVideoVisibilityRequestDto;
import com.example.admin.services.AdminVideoService;
import com.example.entity.VideoVisibility;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/videos")
public class AdminVideoController {

    private final AdminVideoService adminVideoService;

    public AdminVideoController(AdminVideoService adminVideoService) {
        this.adminVideoService = adminVideoService;
    }

    @GetMapping
    public ResponseEntity<Page<AdminVideoResponseDto>> getVideos(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String uploaderName,
            @RequestParam(required = false) VideoVisibility visibility,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminVideoService.getVideos(
                search,
                uploaderName,
                visibility,
                fromDate,
                toDate,
                page,
                size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminVideoResponseDto> getVideo(
            @PathVariable UUID id) {
        return ResponseEntity.ok(adminVideoService.getVideo(id));
    }

    @PatchMapping("/{id}/visibility")
    public ResponseEntity<AdminVideoResponseDto> changeVisibility(
            @PathVariable UUID id,
            @Valid @RequestBody AdminVideoVisibilityRequestDto request) {
        return ResponseEntity.ok(
                adminVideoService.changeVisibility(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(@PathVariable UUID id)
            throws IOException {
        adminVideoService.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }
}
