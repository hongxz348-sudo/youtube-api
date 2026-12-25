package com.example.user.dto;

public record ReportFileDto(
    byte[] content,
    String filename
) {
}
