package com.example.user.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.example.user.reports.ReportPeriod;

public record ReportDateRange(
    ReportPeriod period,
    LocalDate startDate,
    LocalDate endDate,
    Instant startInstant,
    Instant endInstant
) {
}
