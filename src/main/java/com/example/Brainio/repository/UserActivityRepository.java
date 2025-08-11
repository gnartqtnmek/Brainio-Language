package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserActivity;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {
    
    // Find user's own activities
    List<UserActivity> findByUserAndIsVisibleTrueOrderByCreatedAtDesc(User user);
    
    // Find activities by type for user
    List<UserActivity> findByUserAndTypeAndIsVisibleTrueOrderByCreatedAtDesc(User user, UserActivity.ActivityType type);
    
    // Find recent activities for user
    List<UserActivity> findByUserAndCreatedAtAfterAndIsVisibleTrueOrderByCreatedAtDesc(User user, LocalDateTime since);
    
    // Find activities within date range
    List<UserActivity> findByUserAndCreatedAtBetweenAndIsVisibleTrueOrderByCreatedAtDesc(User user, LocalDateTime start, LocalDateTime end);
    
    // Find activities for friends' feed (activities of user's friends)
    @Query("""
        SELECT ua FROM UserActivity ua 
        WHERE ua.user IN (
            SELECT CASE WHEN f.user = :user THEN f.friend ELSE f.user END 
            FROM Friendship f 
            WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED'
        ) AND ua.isVisible = true 
        ORDER BY ua.createdAt DESC
        """)
    List<UserActivity> findFriendsActivities(@Param("user") User user);
    
    // Find recent friends' activities (for activity feed)
    @Query("""
        SELECT ua FROM UserActivity ua 
        WHERE ua.user IN (
            SELECT CASE WHEN f.user = :user THEN f.friend ELSE f.user END 
            FROM Friendship f 
            WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED'
        ) AND ua.isVisible = true AND ua.createdAt > :since
        ORDER BY ua.createdAt DESC
        """)
    List<UserActivity> findRecentFriendsActivities(@Param("user") User user, @Param("since") LocalDateTime since);
    
    // Count activities by type for user
    Long countByUserAndType(User user, UserActivity.ActivityType type);
    
    // Count total activities for user
    Long countByUser(User user);
    
    // Find today's activities for user
    @Query("SELECT ua FROM UserActivity ua WHERE ua.user = :user AND ua.createdAt >= :startOfDay AND ua.createdAt < :endOfDay AND ua.isVisible = true ORDER BY ua.createdAt DESC")
    List<UserActivity> findTodaysActivities(@Param("user") User user, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    // Find activities that earned points
    List<UserActivity> findByUserAndPointsEarnedGreaterThanAndIsVisibleTrueOrderByCreatedAtDesc(User user, Integer minPoints);
    
    // Calculate total points earned from activities
    @Query("SELECT COALESCE(SUM(ua.pointsEarned), 0) FROM UserActivity ua WHERE ua.user = :user")
    Integer getTotalPointsFromActivities(@Param("user") User user);
    
    // Find most active users (by activity count)
    @Query("SELECT ua.user, COUNT(ua) as activityCount FROM UserActivity ua WHERE ua.isVisible = true GROUP BY ua.user ORDER BY activityCount DESC")
    List<Object[]> findMostActiveUsers();
    
    // Find popular activity types
    @Query("SELECT ua.type, COUNT(ua) as activityCount FROM UserActivity ua WHERE ua.isVisible = true GROUP BY ua.type ORDER BY activityCount DESC")
    List<Object[]> findPopularActivityTypes();
    
    // Find activities with high point earnings
    List<UserActivity> findByPointsEarnedGreaterThanEqualAndIsVisibleTrueOrderByPointsEarnedDesc(Integer minPoints);
    
    // Find activities for a specific achievement
    List<UserActivity> findByRelatedAchievementAndIsVisibleTrueOrderByCreatedAtDesc(com.example.Brainio.entity.Achievement achievement);
    
    // Find activities for a specific lesson
    List<UserActivity> findByRelatedLessonAndIsVisibleTrueOrderByCreatedAtDesc(com.example.Brainio.entity.Lesson lesson);
    
    // Find activities for a specific story
    List<UserActivity> findByRelatedStoryAndIsVisibleTrueOrderByCreatedAtDesc(com.example.Brainio.entity.Story story);
    
    // Clean up old activities (for maintenance)
    @Query("DELETE FROM UserActivity ua WHERE ua.createdAt < :cutoffDate")
    void deleteOldActivities(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Find activities by metadata (JSON search - database dependent)
    @Query("SELECT ua FROM UserActivity ua WHERE ua.metadata LIKE %:searchTerm% AND ua.isVisible = true ORDER BY ua.createdAt DESC")
    List<UserActivity> findByMetadataContaining(@Param("searchTerm") String searchTerm);
}
