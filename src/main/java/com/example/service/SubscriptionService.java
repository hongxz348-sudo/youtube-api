package com.example.service;

import java.util.List;
import java.util.UUID;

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

    private SubscriptionResponseDto toResponse(Subscription subscription) {
        return new SubscriptionResponseDto(
                subscription.getId(),
                subscription.getSubscriberId(),
                subscription.getChannelId(),
                subscription.getCreatedAt());
    }
}
