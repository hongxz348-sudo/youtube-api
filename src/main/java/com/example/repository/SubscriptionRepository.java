package com.example.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription,UUID> {

    boolean existsBySubscriberIdAndChannelId(UUID subscriberId, UUID channelId);

    Optional<Subscription> findBySubscriberIdAndChannelId(
            UUID subscriberId,
            UUID channelId);

    List<Subscription> findBySubscriberId(UUID subscriberId);

    List<Subscription> findByChannelIdOrderByCreatedAtDesc(UUID channelId);

    long countByChannelId(UUID channelId);
}
