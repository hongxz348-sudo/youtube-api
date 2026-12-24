package com.example.dashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.Authentication;

import com.example.dashboard.dto.DashboardSubscriptionResponseDto;
import com.example.dashboard.services.DashboardSubscriptionService;
import com.example.entity.AppUser;
import com.example.entity.Subscription;
import com.example.repository.AppUserRepository;
import com.example.repository.SubscriptionRepository;

class DashboardSubscriptionServiceTest {

    @Test
    void returnsSubscribersToAuthenticatedChannel() {
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);
        DashboardSubscriptionService service =
                new DashboardSubscriptionService(
                        subscriptionRepository,
                        appUserRepository);

        UUID channelId = UUID.randomUUID();
        UUID subscriberId = UUID.randomUUID();
        Instant fromDate = Instant.parse("2026-12-01T00:00:00Z");
        Instant toDate = Instant.parse("2026-12-31T23:59:59Z");
        AppUser channel = mock(AppUser.class);
        AppUser subscriber = mock(AppUser.class);
        Subscription subscription = mock(Subscription.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("owner@example.com");
        when(appUserRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(channel));
        when(channel.getId()).thenReturn(channelId);
        when(subscriptionRepository.findChannelSubscribers(
                eq(channelId),
                eq("subscriber"),
                eq(fromDate),
                eq(toDate),
                any())).thenReturn(
                        new PageImpl<>(List.of(subscription)));
        when(subscription.getSubscriberId()).thenReturn(subscriberId);
        when(appUserRepository.findAllById(List.of(subscriberId)))
                .thenReturn(List.of(subscriber));
        when(subscriber.getId()).thenReturn(subscriberId);
        when(subscriber.getUsername()).thenReturn("subscriber");
        when(subscriber.getEmail()).thenReturn("subscriber@example.com");
        when(subscriber.getProfileKey()).thenReturn("profile-key");
        when(subscription.getId()).thenReturn(UUID.randomUUID());
        when(subscription.getCreatedAt()).thenReturn(
                Instant.parse("2026-12-10T10:00:00Z"));

        Page<DashboardSubscriptionResponseDto> response =
                service.getMySubscribers(
                        authentication,
                        " subscriber ",
                        fromDate,
                        toDate,
                        0,
                        10);

        assertEquals(1, response.getTotalElements());
        assertEquals("subscriber", response.getContent().get(0)
                .subscriberUsername());
        assertEquals("subscriber@example.com", response.getContent().get(0)
                .subscriberEmail());
        assertEquals("/users/" + subscriberId + "/profile",
                response.getContent().get(0).subscriberProfileUrl());
    }
}
