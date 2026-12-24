package com.example.dashboard.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.example.dashboard.dto.ReportDateRange;
import com.example.dashboard.reports.ReportPeriod;

@Component
public class ReportPeriodResolver {

    public ReportDateRange resolve(
            ReportPeriod period,
            LocalDate startDate,
            LocalDate endDate) {
        if (period == null) {
            if (startDate == null && endDate == null) {
                return allTime();
            }

            return custom(startDate, endDate);
        }

        if (period == ReportPeriod.CUSTOM) {
            return custom(startDate, endDate);
        }

        if (startDate != null || endDate != null) {
            throw badRequest(
                    "Custom dates cannot be used with a preset period");
        }

        if (period == ReportPeriod.ALL_TIME) {
            return allTime();
        }

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate calculatedStart =
                today.minusDays(period.getDays() - 1L);

        return create(
                period,
                calculatedStart,
                today);
    }

    private ReportDateRange custom(
            LocalDate startDate,
            LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw badRequest(
                    "Both startDate and endDate are required for a custom range");
        }

        return create(
                ReportPeriod.CUSTOM,
                startDate,
                endDate);
    }

    private ReportDateRange allTime() {
        return new ReportDateRange(
                ReportPeriod.ALL_TIME,
                null,
                null,
                null,
                null);
    }

    private ReportDateRange create(
            ReportPeriod period,
            LocalDate startDate,
            LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw badRequest(
                    "startDate must not be later than endDate");
        }

        Instant startInstant = startDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();
        Instant endInstant = endDate
                .atTime(LocalTime.MAX)
                .atZone(ZoneOffset.UTC)
                .toInstant();

        return new ReportDateRange(
                period,
                startDate,
                endDate,
                startInstant,
                endInstant);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message);
    }
}
