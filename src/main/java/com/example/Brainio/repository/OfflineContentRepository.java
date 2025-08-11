package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.OfflineContent;
import com.example.Brainio.entity.OfflineContent.ContentType;
import com.example.Brainio.entity.OfflineContent.DownloadStatus;
import com.example.Brainio.entity.User;

@Repository
public interface OfflineContentRepository extends JpaRepository<OfflineContent, Long> {
    
    // Find user's offline content
    List<OfflineContent> findByUserOrderByPriorityAscCreatedAtDesc(User user);
    
    // Find downloaded content
    List<OfflineContent> findByUserAndIsAvailableOfflineTrueOrderByLastAccessedAtDesc(User user);
    
    // Find content by type and user
    List<OfflineContent> findByUserAndContentTypeOrderByCreatedAtDesc(User user, ContentType contentType);
    
    // Find content by status
    List<OfflineContent> findByUserAndStatusOrderByPriorityAsc(User user, DownloadStatus status);
    
    // Find pending downloads
    List<OfflineContent> findByUserAndStatusInOrderByPriorityAsc(User user, List<DownloadStatus> statuses);
    
    // Find specific content
    Optional<OfflineContent> findByUserAndContentTypeAndContentId(User user, ContentType contentType, Long contentId);
    
    // Check if content exists for user
    @Query("SELECT COUNT(oc) > 0 FROM OfflineContent oc WHERE oc.user = :user AND " +
           "oc.contentType = :contentType AND oc.contentId = :contentId")
    boolean existsByUserAndContentTypeAndContentId(@Param("user") User user, 
                                                  @Param("contentType") ContentType contentType, 
                                                  @Param("contentId") Long contentId);
    
    // Find expired content
    @Query("SELECT oc FROM OfflineContent oc WHERE oc.expiresAt IS NOT NULL AND oc.expiresAt < :now")
    List<OfflineContent> findExpiredContent(@Param("now") LocalDateTime now);
    
    // Find content needing refresh
    @Query("SELECT oc FROM OfflineContent oc WHERE oc.user = :user AND " +
           "(oc.expiresAt IS NOT NULL AND oc.expiresAt < :now OR " +
           "oc.downloadedAt IS NOT NULL AND oc.downloadedAt < :refreshThreshold)")
    List<OfflineContent> findContentNeedingRefresh(@Param("user") User user, 
                                                  @Param("now") LocalDateTime now,
                                                  @Param("refreshThreshold") LocalDateTime refreshThreshold);
    
    // Calculate total size for user
    @Query("SELECT COALESCE(SUM(oc.sizeBytes), 0) FROM OfflineContent oc WHERE oc.user = :user AND oc.isAvailableOffline = true")
    Long getTotalSizeForUser(@Param("user") User user);
    
    // Count content by type for user
    @Query("SELECT oc.contentType, COUNT(oc) FROM OfflineContent oc WHERE oc.user = :user " +
           "AND oc.isAvailableOffline = true GROUP BY oc.contentType")
    List<Object[]> countContentByType(@Param("user") User user);
    
    // Find high priority content
    @Query("SELECT oc FROM OfflineContent oc WHERE oc.user = :user AND oc.priority <= 3 " +
           "AND oc.status IN ('PENDING', 'FAILED') ORDER BY oc.priority ASC")
    List<OfflineContent> findHighPriorityContent(@Param("user") User user);
    
    // Find auto-download content
    List<OfflineContent> findByUserAndIsAutoDownloadTrueAndStatusNot(User user, DownloadStatus status);
    
    // Find recently accessed content
    @Query("SELECT oc FROM OfflineContent oc WHERE oc.user = :user AND oc.isAvailableOffline = true " +
           "AND oc.lastAccessedAt >= :since ORDER BY oc.lastAccessedAt DESC")
    List<OfflineContent> findRecentlyAccessedContent(@Param("user") User user, 
                                                    @Param("since") LocalDateTime since);
    
    // Find unused content (not accessed recently)
    @Query("SELECT oc FROM OfflineContent oc WHERE oc.user = :user AND oc.isAvailableOffline = true " +
           "AND (oc.lastAccessedAt IS NULL OR oc.lastAccessedAt < :threshold)")
    List<OfflineContent> findUnusedContent(@Param("user") User user, 
                                         @Param("threshold") LocalDateTime threshold);
    
    // Get download statistics
    @Query("SELECT oc.status, COUNT(oc), COALESCE(SUM(oc.sizeBytes), 0) FROM OfflineContent oc " +
           "WHERE oc.user = :user GROUP BY oc.status")
    List<Object[]> getDownloadStatistics(@Param("user") User user);
    
    // Find failed downloads
    List<OfflineContent> findByUserAndStatusOrderByUpdatedAtDesc(User user, DownloadStatus status);
    
    // Clean up old content
    @Query("DELETE FROM OfflineContent oc WHERE oc.isAvailableOffline = false AND " +
           "oc.status IN ('FAILED', 'CANCELLED') AND oc.updatedAt < :cutoffDate")
    void cleanupOldFailedContent(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Update content status
    @Query("UPDATE OfflineContent oc SET oc.status = :newStatus WHERE oc.id = :contentId")
    void updateContentStatus(@Param("contentId") Long contentId, @Param("newStatus") DownloadStatus newStatus);
    
    // Mark expired content
    @Query("UPDATE OfflineContent oc SET oc.status = 'EXPIRED', oc.isAvailableOffline = false " +
           "WHERE oc.expiresAt IS NOT NULL AND oc.expiresAt < :now")
    void markExpiredContent(@Param("now") LocalDateTime now);
}
