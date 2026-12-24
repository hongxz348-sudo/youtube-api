package com.example.controllers;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.SubscriptionRequestDto;
import com.example.dto.SubscriptionResponseDto;
import com.example.dto.SubscriptionStatusResponseDto;
import com.example.services.SubscriptionService;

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
    public ResponseEntity<Page<SubscriptionResponseDto>> getSubscriptions(
            Authentication authentication,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false)
            @DateTimeFormat(iso = ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = ISO.DATE_TIME) Instant toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                subscriptionService.getSubscriptions(
                        authentication,
                        keyword,
                        fromDate,
                        toDate,
                        page,
                        size));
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
