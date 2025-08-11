package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Achievement;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserAchievement;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    
    // Find all achievements for user
    List<UserAchievement> findByUserOrderByUnlockedAtDesc(User user);
    
    // Find displayed achievements for user (for profile)
    List<UserAchievement> findByUserAndIsDisplayedTrueOrderByUnlockedAtDesc(User user);
    
    // Check if user has specific achievement
    boolean existsByUserAndAchievement(User user, Achievement achievement);
    
    // Find specific user achievement
    Optional<UserAchievement> findByUserAndAchievement(User user, Achievement achievement);
    
    // Find recent achievements (for notifications)
    List<UserAchievement> findByUserAndIsNotifiedFalseOrderByUnlockedAtDesc(User user);
    
    // Find achievements unlocked within date range
    List<UserAchievement> findByUserAndUnlockedAtBetween(User user, LocalDateTime startDate, LocalDateTime endDate);
    
    // Count total achievements for user
    long countByUser(User user);
    
    // Count achievements by type for user
    @Query("SELECT COUNT(ua) FROM UserAchievement ua WHERE ua.user = :user AND ua.achievement.type = :type")
    long countByUserAndAchievementType(@Param("user") User user, @Param("type") Achievement.AchievementType type);
    
    // Find achievements unlocked today using LocalDateTime parameters
    @Query("SELECT ua FROM UserAchievement ua WHERE ua.user = :user AND ua.unlockedAt >= :startOfDay AND ua.unlockedAt < :endOfDay ORDER BY ua.unlockedAt DESC")
    List<UserAchievement> findTodaysAchievements(@Param("user") User user, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    // Calculate total reward points earned from achievements
    @Query("SELECT COALESCE(SUM(ua.achievement.rewardPoints), 0) FROM UserAchievement ua WHERE ua.user = :user")
    Integer getTotalAchievementPoints(@Param("user") User user);
    
    // Find top achievers (users with most achievements)
    @Query("SELECT ua.user, COUNT(ua) as achievementCount FROM UserAchievement ua GROUP BY ua.user ORDER BY achievementCount DESC")
    List<Object[]> findTopAchievers();
    
    // Find users who unlocked specific achievement
    List<UserAchievement> findByAchievementOrderByUnlockedAtAsc(Achievement achievement);
}
