package com.example.dashboard.services;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.dashboard.dto.DashboardSubscriptionResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Subscription;
import com.example.repository.AppUserRepository;
import com.example.repository.SubscriptionRepository;

@Service
public class DashboardSubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final AppUserRepository appUserRepository;

    public DashboardSubscriptionService(
            SubscriptionRepository subscriptionRepository,
            AppUserRepository appUserRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional(readOnly = true)
    public Page<DashboardSubscriptionResponseDto> getMySubscribers(
            Authentication authentication,
            String keyword,
            Instant fromDate,
            Instant toDate,
            int page,
            int size) {
        AppUser channel = appUserRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        validatePagination(page, size);

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "fromDate must not be after toDate");
        }

        String searchKeyword =
                keyword == null || keyword.isBlank() ? null : keyword.trim();
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending());

        Page<Subscription> subscriptions =
                subscriptionRepository.findChannelSubscribers(
                        channel.getId(),
                        searchKeyword,
                        fromDate,
                        toDate,
                        pageable);

        Map<UUID, AppUser> subscribers = new HashMap<>();
        appUserRepository.findAllById(
                subscriptions.getContent().stream()
                        .map(Subscription::getSubscriberId)
                        .toList())
                .forEach(subscriber ->
                        subscribers.put(subscriber.getId(), subscriber));

        return subscriptions.map(subscription -> {
            AppUser subscriber =
                    subscribers.get(subscription.getSubscriberId());

            return new DashboardSubscriptionResponseDto(
                    subscription.getId(),
                    subscription.getSubscriberId(),
                    subscriber == null ? null : subscriber.getUsername(),
                    subscriber == null ? null : subscriber.getEmail(),
                    subscriber == null || subscriber.getProfileKey() == null
                            ? null
                            : "/users/" + subscriber.getId() + "/profile",
                    subscription.getCreatedAt());
        });
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must not be negative");
        }

        if (size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Size must be between 1 and 50");
        }
    }
}
