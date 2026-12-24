package com.example.dashboard.dto;

public record ReportFileDto(
    byte[] content,
    String filename
) {
}
