package com.example.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.SubscriptionRequestDto;
import com.example.entity.AppUser;
import com.example.repository.AppUserRepository;
import com.example.repository.SubscriptionRepository;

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
}
