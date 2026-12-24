package com.example.services;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.SubscriptionRequestDto;
import com.example.dto.SubscriptionResponseDto;
import com.example.dto.SubscriptionStatusResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Subscription;
import com.example.repository.AppUserRepository;
import com.example.repository.SubscriptionRepository;

import jakarta.transaction.Transactional;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final AppUserRepository appUserRepository;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            AppUserRepository appUserRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public SubscriptionResponseDto createSubscription(
            SubscriptionRequestDto request,
            Authentication authentication) {
        AppUser subscriber = getCurrentUser(authentication);
        UUID channelId = request.getChannelId();

        if (subscriber.getId().equals(channelId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Users cannot subscribe to themselves");
        }

        if (!appUserRepository.existsById(channelId)) {
            throw notFound("Channel");
        }

        if (subscriptionRepository.existsBySubscriberIdAndChannelId(
                subscriber.getId(),
                channelId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Already subscribed");
        }

        Subscription subscription = new Subscription();
        subscription.setSubscriberId(subscriber.getId());
        subscription.setChannelId(channelId);

        return toResponse(subscriptionRepository.save(subscription));
    }

    public List<SubscriptionResponseDto> getSubscriptions(
            Authentication authentication) {
        AppUser subscriber = getCurrentUser(authentication);

        return subscriptionRepository.findBySubscriberId(subscriber.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Page<SubscriptionResponseDto> getSubscriptions(
            Authentication authentication,
            String keyword,
            Instant fromDate,
            Instant toDate,
            int page,
            int size) {
        AppUser subscriber = getCurrentUser(authentication);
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
                subscriptionRepository.findSubscriptions(
                        subscriber.getId(),
                        searchKeyword,
                        fromDate,
                        toDate,
                        pageable);

        Map<UUID, AppUser> channels = new HashMap<>();
        appUserRepository.findAllById(
                subscriptions.getContent().stream()
                        .map(Subscription::getChannelId)
                        .toList())
                .forEach(channel -> channels.put(channel.getId(), channel));

        return subscriptions.map(subscription -> {
            AppUser channel = channels.get(subscription.getChannelId());
            return toResponse(
                    subscription,
                    channel == null ? null : channel.getUsername(),
                    channel == null ? null : channel.getEmail());
        });
    }

    public SubscriptionStatusResponseDto getStatus(
            UUID channelId,
            Authentication authentication) {
        AppUser subscriber = getCurrentUser(authentication);

        if (!appUserRepository.existsById(channelId)) {
            throw notFound("Channel");
        }

        boolean subscribed = subscriptionRepository
                .existsBySubscriberIdAndChannelId(
                        subscriber.getId(),
                        channelId);

        return new SubscriptionStatusResponseDto(
                subscribed,
                subscriptionRepository.countByChannelId(channelId));
    }

    @Transactional
    public void deleteSubscription(
            UUID channelId,
            Authentication authentication) {
        AppUser subscriber = getCurrentUser(authentication);

        Subscription subscription = subscriptionRepository
                .findBySubscriberIdAndChannelId(
                        subscriber.getId(),
                        channelId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subscription not found"));

        subscriptionRepository.delete(subscription);
    }

    private AppUser getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        return appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));
    }

    private ResponseStatusException notFound(String resource) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                resource + " not found");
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

    private SubscriptionResponseDto toResponse(Subscription subscription) {
        return toResponse(subscription, null, null);
    }

    private SubscriptionResponseDto toResponse(
            Subscription subscription,
            String channelUsername,
            String channelEmail) {
        return new SubscriptionResponseDto(
                subscription.getId(),
                subscription.getSubscriberId(),
                subscription.getChannelId(),
                channelUsername,
                channelEmail,
                subscription.getCreatedAt());
    }
}
