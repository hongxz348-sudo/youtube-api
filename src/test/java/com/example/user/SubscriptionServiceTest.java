package com.example.user;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.SubscriptionRequestDto;
import com.example.dto.SubscriptionResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Subscription;
import com.example.repository.AppUserRepository;
import com.example.repository.SubscriptionRepository;
import com.example.services.SubscriptionService;

class SubscriptionServiceTest {

    @Test
    void createSubscriptionRejectsDuplicate() {
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        SubscriptionService service = new SubscriptionService(
                subscriptionRepository,
                appUserRepository);

        UUID subscriberId = UUID.randomUUID();
        UUID channelId = UUID.randomUUID();
        AppUser subscriber = mock(AppUser.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("subscriber@example.com");
        when(appUserRepository.findByEmail("subscriber@example.com"))
                .thenReturn(Optional.of(subscriber));
        when(subscriber.getId()).thenReturn(subscriberId);
        when(appUserRepository.existsById(channelId)).thenReturn(true);
        when(subscriptionRepository.existsBySubscriberIdAndChannelId(
                subscriberId,
                channelId)).thenReturn(true);

        SubscriptionRequestDto request = new SubscriptionRequestDto();
        request.setChannelId(channelId);

        assertThrows(
                ResponseStatusException.class,
                () -> service.createSubscription(request, authentication));
    }

    @Test
    void searchesSubscriptionsByChannelAndDateRange() {
        SubscriptionRepository subscriptionRepository =
                mock(SubscriptionRepository.class);
        AppUserRepository appUserRepository = mock(AppUserRepository.class);
        SubscriptionService service = new SubscriptionService(
                subscriptionRepository,
                appUserRepository);

        UUID subscriberId = UUID.randomUUID();
        UUID channelId = UUID.randomUUID();
        Instant fromDate = Instant.parse("2026-12-01T00:00:00Z");
        Instant toDate = Instant.parse("2026-12-31T23:59:59Z");
        AppUser subscriber = mock(AppUser.class);
        AppUser channel = mock(AppUser.class);
        Subscription subscription = mock(Subscription.class);
        Authentication authentication = mock(Authentication.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("subscriber@example.com");
        when(appUserRepository.findByEmail("subscriber@example.com"))
                .thenReturn(Optional.of(subscriber));
        when(subscriber.getId()).thenReturn(subscriberId);
        when(subscriptionRepository.findSubscriptions(
                eq(subscriberId),
                eq("channel"),
                eq(fromDate),
                eq(toDate),
                any())).thenReturn(new PageImpl<>(List.of(subscription)));
        when(subscription.getChannelId()).thenReturn(channelId);
        when(appUserRepository.findAllById(List.of(channelId)))
                .thenReturn(List.of(channel));
        when(channel.getId()).thenReturn(channelId);
        when(channel.getUsername()).thenReturn("channel");
        when(channel.getEmail()).thenReturn("channel@example.com");
        when(subscription.getId()).thenReturn(UUID.randomUUID());
        when(subscription.getSubscriberId()).thenReturn(subscriberId);
        when(subscription.getCreatedAt()).thenReturn(
                Instant.parse("2026-12-10T10:00:00Z"));

        Page<SubscriptionResponseDto> response = service.getSubscriptions(
                authentication,
                " channel ",
                fromDate,
                toDate,
                0,
                10);

        assertEquals(1, response.getTotalElements());
        assertEquals("channel", response.getContent().get(0)
                .getChannelUsername());
        assertEquals("channel@example.com", response.getContent().get(0)
                .getChannelEmail());
    }
}
