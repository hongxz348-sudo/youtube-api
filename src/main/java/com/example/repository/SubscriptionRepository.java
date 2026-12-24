package com.example.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription,UUID> {

    boolean existsBySubscriberIdAndChannelId(UUID subscriberId, UUID channelId);

    Optional<Subscription> findBySubscriberIdAndChannelId(
            UUID subscriberId,
            UUID channelId);

    List<Subscription> findBySubscriberId(UUID subscriberId);

    List<Subscription> findByChannelIdOrderByCreatedAtDesc(UUID channelId);

    long countByChannelId(UUID channelId);

    @Query("""
            SELECT COUNT(s) FROM Subscription s
            WHERE s.channelId = :channelId
            AND (:startDate IS NULL OR s.createdAt >= :startDate)
            AND (:endDate IS NULL OR s.createdAt <= :endDate)
            """)
    long countReportSubscribers(
            @Param("channelId") UUID channelId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("""
            SELECT s FROM Subscription s, AppUser u
            WHERE s.subscriberId = :subscriberId
            AND s.channelId = u.id
            AND (
                :keyword IS NULL
                OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (:fromDate IS NULL OR s.createdAt >= :fromDate)
            AND (:toDate IS NULL OR s.createdAt <= :toDate)
            """)
    Page<Subscription> findSubscriptions(
            @Param("subscriberId") UUID subscriberId,
            @Param("keyword") String keyword,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable);

    @Query("""
            SELECT s FROM Subscription s, AppUser u
            WHERE s.channelId = :channelId
            AND s.subscriberId = u.id
            AND (
                :keyword IS NULL
                OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (:fromDate IS NULL OR s.createdAt >= :fromDate)
            AND (:toDate IS NULL OR s.createdAt <= :toDate)
            """)
    Page<Subscription> findChannelSubscribers(
            @Param("channelId") UUID channelId,
            @Param("keyword") String keyword,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable);
}
