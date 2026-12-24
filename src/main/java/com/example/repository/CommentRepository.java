package com.example.repository;

import java.util.UUID;
import java.util.List;
import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment,UUID> {

    List<Comment> findByVideo_IdOrderByCreatedAtDesc(UUID videoId);

    List<Comment> findByVideo_IdAndParentCommentIsNullOrderByCreatedAtDesc(
            UUID videoId);

    List<Comment> findByVideo_IdInOrderByCreatedAtDesc(List<UUID> videoIds);

    List<Comment> findByParentComment_IdOrderByCreatedAtAsc(
            UUID parentCommentId);

    long countByParentComment_Id(UUID parentCommentId);

    void deleteByParentComment_Id(UUID parentCommentId);

    long countByVideo_Id(UUID videoId);

    @Query("""
            SELECT COUNT(c) FROM Comment c
            WHERE c.video.uploader.email = :email
            AND (:startDate IS NULL OR c.createdAt >= :startDate)
            AND (:endDate IS NULL OR c.createdAt <= :endDate)
            """)
    long countReportComments(
            @Param("email") String email,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("""
            SELECT c FROM Comment c
            WHERE c.video.uploader.email = :email
            AND (:videoId IS NULL OR c.video.id = :videoId)
            AND (
                :keyword IS NULL
                OR LOWER(c.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Comment> findDashboardComments(
            @Param("email") String email,
            @Param("videoId") UUID videoId,
            @Param("keyword") String keyword,
            Pageable pageable);
}
