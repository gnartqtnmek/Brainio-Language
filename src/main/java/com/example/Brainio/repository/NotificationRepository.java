package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Notification;
import com.example.Brainio.entity.User;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Find user's notifications (most recent first)
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    
    // Find unread notifications for user
    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);
    
    // Find notifications by type for user
    List<Notification> findByUserAndTypeOrderByCreatedAtDesc(User user, Notification.NotificationType type);
    
    // Find notifications by priority for user
    List<Notification> findByUserAndPriorityOrderByCreatedAtDesc(User user, Notification.NotificationPriority priority);
    
    // Find actionable notifications (require user action)
    List<Notification> findByUserAndIsActionableTrueAndIsReadFalseOrderByCreatedAtDesc(User user);
    
    // Find recent notifications (within last N hours)
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.createdAt >= :sinceDate ORDER BY n.createdAt DESC")
    List<Notification> findRecentNotifications(@Param("user") User user, @Param("sinceDate") LocalDateTime sinceDate);
    
    // Count unread notifications for user
    Long countByUserAndIsReadFalse(User user);
    
    // Count unread actionable notifications for user
    Long countByUserAndIsActionableTrueAndIsReadFalse(User user);
    
    // Count notifications by type for user
    Long countByUserAndType(User user, Notification.NotificationType type);
    
    // Find notifications within date range
    List<Notification> findByUserAndCreatedAtBetweenOrderByCreatedAtDesc(User user, LocalDateTime start, LocalDateTime end);
    
    // Find non-expired notifications
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND (n.expiresAt IS NULL OR n.expiresAt > :now) ORDER BY n.createdAt DESC")
    List<Notification> findNonExpiredNotifications(@Param("user") User user, @Param("now") LocalDateTime now);
    
    // Find expired notifications (for cleanup)
    @Query("SELECT n FROM Notification n WHERE n.expiresAt IS NOT NULL AND n.expiresAt <= :now")
    List<Notification> findExpiredNotifications(@Param("now") LocalDateTime now);
    
    // Find notifications from specific sender
    List<Notification> findByUserAndSenderOrderByCreatedAtDesc(User user, User sender);
    
    // Find high priority unread notifications
    List<Notification> findByUserAndPriorityAndIsReadFalseOrderByCreatedAtDesc(User user, Notification.NotificationPriority priority);
    
    // Mark all notifications as read for user
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.user = :user AND n.isRead = false")
    void markAllAsReadForUser(@Param("user") User user, @Param("readAt") LocalDateTime readAt);
    
    // Mark notifications of specific type as read
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.user = :user AND n.type = :type AND n.isRead = false")
    void markTypeAsReadForUser(@Param("user") User user, @Param("type") Notification.NotificationType type, @Param("readAt") LocalDateTime readAt);
    
    // Delete old read notifications (for cleanup)
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.isRead = true AND n.createdAt < :cutoffDate")
    void deleteOldReadNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Delete expired notifications
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.expiresAt IS NOT NULL AND n.expiresAt <= :now")
    void deleteExpiredNotifications(@Param("now") LocalDateTime now);
    
    // Find notifications related to specific achievement
    List<Notification> findByUserAndRelatedAchievementOrderByCreatedAtDesc(User user, com.example.Brainio.entity.Achievement achievement);
    
    // Find notifications related to specific club
    List<Notification> findByUserAndRelatedClubOrderByCreatedAtDesc(User user, com.example.Brainio.entity.Club club);
    
    // Find notifications related to specific friendship
    List<Notification> findByUserAndRelatedFriendshipOrderByCreatedAtDesc(User user, com.example.Brainio.entity.Friendship friendship);
    
    // Find notifications with action URL
    List<Notification> findByUserAndActionUrlIsNotNullOrderByCreatedAtDesc(User user);
    
    // Get notification statistics for user
    @Query("""
        SELECT n.type, COUNT(n) as count, 
               SUM(CASE WHEN n.isRead = false THEN 1 ELSE 0 END) as unreadCount
        FROM Notification n 
        WHERE n.user = :user 
        GROUP BY n.type 
        ORDER BY count DESC
        """)
    List<Object[]> getNotificationStatistics(@Param("user") User user);
}
