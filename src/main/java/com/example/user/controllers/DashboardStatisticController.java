package com.example.user.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.user.dto.DashboardInteractionsResponseDto;
import com.example.user.dto.DashboardStatisticResponseDto;
import com.example.user.services.DashboardInteractionService;
import com.example.user.services.DashboardStatisticService;

@RestController
@RequestMapping("/api/dashboard/statistics")
public class DashboardStatisticController {

    private final DashboardStatisticService dashboardStatisticService;
    private final DashboardInteractionService dashboardInteractionService;

    public DashboardStatisticController(
            DashboardStatisticService dashboardStatisticService,
            DashboardInteractionService dashboardInteractionService) {
        this.dashboardStatisticService = dashboardStatisticService;
        this.dashboardInteractionService = dashboardInteractionService;
    }

    @GetMapping
    public ResponseEntity<DashboardStatisticResponseDto> getMyStatistics(Authentication authentication) {
        return ResponseEntity.ok(
            dashboardStatisticService.getMyStatistics(authentication)
        );
    }

    @GetMapping("/interactions")
    public ResponseEntity<DashboardInteractionsResponseDto> getMyInteractions(
            Authentication authentication) {
        return ResponseEntity.ok(
                dashboardInteractionService.getMyInteractions(authentication));
    }

}
