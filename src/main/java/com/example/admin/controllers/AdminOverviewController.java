package com.example.admin.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.admin.dto.AdminOverviewResponseDto;
import com.example.admin.services.AdminOverviewService;

@RestController
@RequestMapping("/api/admin/overview")
public class AdminOverviewController {

    private final AdminOverviewService adminOverviewService;

    public AdminOverviewController(AdminOverviewService adminOverviewService) {
        this.adminOverviewService = adminOverviewService;
    }

    @GetMapping
    public ResponseEntity<AdminOverviewResponseDto> getOverview() {
        return ResponseEntity.ok(adminOverviewService.getOverview());
    }
}
