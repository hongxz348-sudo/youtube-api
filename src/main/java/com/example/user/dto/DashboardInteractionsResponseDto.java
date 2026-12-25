package com.example.user.dto;

import java.util.List;

public record DashboardInteractionsResponseDto(
    List<DashboardInteractionUserDto> likes,
    List<DashboardInteractionUserDto> comments,
    List<DashboardInteractionUserDto> subscriptions
) {
}
