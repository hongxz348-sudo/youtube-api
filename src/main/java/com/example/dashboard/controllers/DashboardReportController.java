package com.example.dashboard.controllers;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dashboard.dto.ReportFileDto;
import com.example.dashboard.reports.ReportFormat;
import com.example.dashboard.reports.ReportType;
import com.example.dashboard.services.DashboardReportService;

@RestController
@RequestMapping("/api/dashboard/reports")
public class DashboardReportController {

    private final DashboardReportService dashboardReportService;

    public DashboardReportController(
            DashboardReportService dashboardReportService) {
        this.dashboardReportService = dashboardReportService;
    }

    @GetMapping
    public ResponseEntity<byte[]> generateReport(
            @RequestParam ReportType type,
            @RequestParam ReportFormat format,
            @RequestParam(required = false) String period,
            @RequestParam(required = false)
            @DateTimeFormat(iso = ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        ReportFileDto report =
                dashboardReportService.generateReport(
                        type,
                        format,
                        period,
                        startDate,
                        endDate,
                        authentication);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.parseMediaType("text/csv;charset=UTF-8"));
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(report.filename())
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(report.content());
    }
}
