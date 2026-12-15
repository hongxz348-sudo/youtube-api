
package com.example.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.entity.Subscription;
import com.example.repository.SubscriptionRepository;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    // Create
    public Subscription createSubscription(Subscription subscription) {
        return subscriptionRepository.save(subscription);
    }

    // Read all
    public List<Subscription> getSubscriptions() {
        return subscriptionRepository.findAll();
    }

    // Read one
    public Subscription getSubscription(UUID id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
    }

    // Update
    public Subscription updateSubscription(UUID id, Subscription updatedSubscription) {

        Subscription existingSubscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        existingSubscription.setSubscriberId(updatedSubscription.getSubscriberId());
        existingSubscription.setChannelId(updatedSubscription.getChannelId());

        return subscriptionRepository.save(existingSubscription);
    }

    // Delete
    public void deleteSubscription(UUID id) {
        subscriptionRepository.deleteById(id);
    }
}
