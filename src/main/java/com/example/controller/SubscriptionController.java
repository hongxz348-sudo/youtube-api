package com.example.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.example.entity.Subscription;
import com.example.service.SubscriptionService;


@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public ResponseEntity<Subscription> createSubscription(@RequestBody Subscription subscription) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.createSubscription(subscription));
    }

    @GetMapping
    public ResponseEntity<List<Subscription>> getSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getSubscriptions());
    }

    @GetMapping("{id}")
    public ResponseEntity<Subscription> getSubscription(@PathVariable UUID id) {
        return ResponseEntity.ok(subscriptionService.getSubscription(id));
    }

    @PostMapping("{id}")
    public ResponseEntity<Subscription> updateSubscription(@PathVariable UUID id,@RequestBody Subscription subscription ) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(id,subscription));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteSubscription(@PathVariable UUID id ) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.ok("Subscription deleted successully");
    }

}
