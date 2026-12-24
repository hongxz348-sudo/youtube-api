package com.example.dashboard.dto;

import java.time.LocalDate;

import com.example.dashboard.reports.ReportPeriod;

public record ChannelPerformanceReportDto(
    String creatorUsername,
    String creatorEmail,
    ReportPeriod period,
    LocalDate startDate,
    LocalDate endDate,
    long totalVideos,
    long totalViews,
    long totalLikes,
    long totalComments,
    long totalSubscribers
) {
}
