package com.example.repository;

import java.util.List;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.entity.Video;
import com.example.entity.VideoStatus;
import com.example.entity.VideoVisibility;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

@Repository
public interface VideoRepository extends JpaRepository<Video, UUID> {
    List<Video> findByVisibilityAndStatus(
            VideoVisibility visibility,
            VideoStatus status
        );

    List<Video> findByUploader_Email(String email);

    @Query("""
            SELECT v FROM Video v
            WHERE v.uploader.email = :email
            AND (:startDate IS NULL OR v.createdAt >= :startDate)
            AND (:endDate IS NULL OR v.createdAt <= :endDate)
            ORDER BY v.createdAt DESC
            """)
    List<Video> findReportVideos(
            @Param("email") String email,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    Page<Video> findByUploader_EmailOrderByCreatedAtDesc(
            String email,
            Pageable pageable);

    Optional<Video> findByIdAndVisibilityAndStatus(
            UUID id,
            VideoVisibility visibility,
            VideoStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Video v
            SET v.viewCount = COALESCE(v.viewCount, 0) + 1
            WHERE v.id = :id
            """)
    int incrementViewCount(@Param("id") UUID id);

    // Video public Filter
    @Query("""
                SELECT v FROM Video v
                    WHERE v.visibility = :visibility
                    AND v.status = :status
                    AND (:categoryId IS NULL OR v.category.id = :categoryId)
                    AND (
                        :keyword IS NULL
                        OR LOWER(v.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(COALESCE(v.description, ''))
                            LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                    ORDER BY v.createdAt DESC
            """)
    Page<Video> searchVideos(
            @Param("keyword") String keyword,
            @Param("categoryId") UUID categoryId,
            @Param("visibility") VideoVisibility visibility,
            @Param("status") VideoStatus status,
            Pageable pageable);

    // Video Dashboard Filter

    @Query("""
            SELECT v FROM Video v
            WHERE v.uploader.email = :email
            AND (
                :keyword IS NULL
                OR LOWER(v.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(v.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (:visibility IS NULL OR v.visibility = :visibility)
            AND (:status IS NULL OR v.status = :status)
        """)
    Page<Video> findDashboardVideos(
            @Param("email") String email,
            @Param("keyword") String keyword,
            @Param("visibility") VideoVisibility visibility,
            @Param("status") VideoStatus status,
            Pageable pageable
        );

    @Query("""
            SELECT v FROM Video v
            WHERE (:keyword IS NULL
                OR LOWER(v.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:uploaderName IS NULL
                OR LOWER(v.uploader.username)
                    LIKE LOWER(CONCAT('%', :uploaderName, '%')))
            AND (:visibility IS NULL OR v.visibility = :visibility)
            AND (:fromDate IS NULL OR v.createdAt >= :fromDate)
            AND (:toDate IS NULL OR v.createdAt <= :toDate)
            """)
    Page<Video> findAdminVideos(
            @Param("keyword") String keyword,
            @Param("uploaderName") String uploaderName,
            @Param("visibility") VideoVisibility visibility,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable);

    // Dashboard Overview data filter
    long countByUploader_Email(String email);
    long countByUploader_EmailAndVisibility(
        String email,
        VideoVisibility visibility
    );
    
}
