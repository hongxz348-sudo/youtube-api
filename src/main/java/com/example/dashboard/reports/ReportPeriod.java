package com.example.dashboard.reports;

public enum ReportPeriod {
    DAYS_7(7),
    DAYS_30(30),
    DAYS_90(90),
    ALL_TIME(null),
    CUSTOM(null);

    private final Integer days;

    ReportPeriod(Integer days) {
        this.days = days;
    }

    public Integer getDays() {
        return days;
    }

    public String getRequestName() {
        return switch (this) {
            case DAYS_7 -> "7_DAYS";
            case DAYS_30 -> "30_DAYS";
            case DAYS_90 -> "90_DAYS";
            case ALL_TIME -> "ALL_TIME";
            case CUSTOM -> "CUSTOM";
        };
    }
}
