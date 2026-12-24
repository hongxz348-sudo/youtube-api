package com.example.dashboard.controllers;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dashboard.dto.DashboardSubscriptionResponseDto;
import com.example.dashboard.services.DashboardSubscriptionService;

@RestController
@RequestMapping("/api/dashboard/subscriptions")
public class DashboardSubscriptionController {

    private final DashboardSubscriptionService dashboardSubscriptionService;

    public DashboardSubscriptionController(
            DashboardSubscriptionService dashboardSubscriptionService) {
        this.dashboardSubscriptionService = dashboardSubscriptionService;
    }

    @GetMapping
    public ResponseEntity<Page<DashboardSubscriptionResponseDto>>
            getMySubscribers(
                    Authentication authentication,
                    @RequestParam(required = false) String keyword,
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = ISO.DATE_TIME) Instant fromDate,
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = ISO.DATE_TIME) Instant toDate,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                dashboardSubscriptionService.getMySubscribers(
                        authentication,
                        keyword,
                        fromDate,
                        toDate,
                        page,
                        size));
    }
}
