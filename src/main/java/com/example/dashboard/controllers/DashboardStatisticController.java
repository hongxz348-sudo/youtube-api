package com.example.dashboard.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.dashboard.dto.DashboardStatisticResponseDto;
import com.example.dashboard.services.DashboardStatisticService;

@RestController
@RequestMapping("/api/dashboard/statistics")
public class DashboardStatisticController {

    private final DashboardStatisticService dashboardStatisticService;

    public DashboardStatisticController(DashboardStatisticService dashboardStatisticService) {
        this.dashboardStatisticService = dashboardStatisticService;
    }

    @GetMapping
    public ResponseEntity<DashboardStatisticResponseDto> getMyStatistics(Authentication authentication) {
        return ResponseEntity.ok(
            dashboardStatisticService.getMyStatistics(authentication)
        );
    }

}
