package com.example.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.SubscriptionRequestDto;
import com.example.dto.SubscriptionResponseDto;
import com.example.dto.SubscriptionStatusResponseDto;
import com.example.service.SubscriptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponseDto> createSubscription(
            @Valid @RequestBody SubscriptionRequestDto request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.createSubscription(
                        request,
                        authentication));
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionResponseDto>> getSubscriptions(
            Authentication authentication) {
        return ResponseEntity.ok(
                subscriptionService.getSubscriptions(authentication));
    }

    @GetMapping("/{channelId}/status")
    public ResponseEntity<SubscriptionStatusResponseDto> getStatus(
            @PathVariable UUID channelId,
            Authentication authentication) {
        return ResponseEntity.ok(
                subscriptionService.getStatus(channelId, authentication));
    }

    @DeleteMapping("/{channelId}")
    public ResponseEntity<Void> deleteSubscription(
            @PathVariable UUID channelId,
            Authentication authentication) {
        subscriptionService.deleteSubscription(
                channelId,
                authentication);
        return ResponseEntity.noContent().build();
    }
}
