package com.example.dashboard.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.example.dashboard.reports.ReportPeriod;

public record ReportDateRange(
    ReportPeriod period,
    LocalDate startDate,
    LocalDate endDate,
    Instant startInstant,
    Instant endInstant
) {
}
