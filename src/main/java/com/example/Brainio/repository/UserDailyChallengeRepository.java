package com.example.Brainio.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.DailyChallenge;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserDailyChallenge;

@Repository
public interface UserDailyChallengeRepository extends JpaRepository<UserDailyChallenge, Long> {
    
    // Find user's challenge progress for specific challenge
    Optional<UserDailyChallenge> findByUserAndChallenge(User user, DailyChallenge challenge);
    
    // Find all user's challenges for today
    @Query("SELECT udc FROM UserDailyChallenge udc WHERE udc.user = :user AND udc.challenge.challengeDate = CURRENT_DATE ORDER BY udc.challenge.difficulty ASC")
    List<UserDailyChallenge> findTodaysChallengesForUser(@Param("user") User user);
    
    // Find user's challenges for specific date
    @Query("SELECT udc FROM UserDailyChallenge udc WHERE udc.user = :user AND udc.challenge.challengeDate = :date ORDER BY udc.challenge.difficulty ASC")
    List<UserDailyChallenge> findUserChallengesForDate(@Param("user") User user, @Param("date") LocalDate date);
    
    // Find completed challenges for user
    List<UserDailyChallenge> findByUserAndCompletedTrueOrderByCompletedAtDesc(User user);
    
    // Find incomplete challenges for user
    List<UserDailyChallenge> findByUserAndCompletedFalseOrderByStartedAtDesc(User user);
    
    // Count completed challenges for user
    long countByUserAndCompletedTrue(User user);
    
    // Count today's completed challenges for user
    @Query("SELECT COUNT(udc) FROM UserDailyChallenge udc WHERE udc.user = :user AND udc.completed = true AND udc.challenge.challengeDate = CURRENT_DATE")
    long countTodaysCompletedChallenges(@Param("user") User user);
    
    // Find challenges completed within date range
    List<UserDailyChallenge> findByUserAndCompletedAtBetween(User user, LocalDateTime startDate, LocalDateTime endDate);
    
    // Calculate total reward points earned from challenges
    @Query("SELECT COALESCE(SUM(udc.challenge.rewardPoints), 0) FROM UserDailyChallenge udc WHERE udc.user = :user AND udc.completed = true")
    Integer getTotalChallengePoints(@Param("user") User user);
    
    // Find user's current streak of daily challenge completion
    @Query(value = """
        SELECT COUNT(*) FROM (
            SELECT udc.challenge_date 
            FROM user_daily_challenges udc 
            JOIN daily_challenges dc ON udc.daily_challenge_id = dc.id 
            WHERE udc.user_id = :userId AND udc.completed = true 
            AND dc.challenge_date <= CURRENT_DATE 
            GROUP BY dc.challenge_date 
            HAVING COUNT(*) > 0 
            ORDER BY dc.challenge_date DESC
        ) AS consecutive_days
        """, nativeQuery = true)
    Integer getCurrentChallengeStreak(@Param("userId") Long userId);
    
    // Check if user has completed any challenge today
    @Query("SELECT COUNT(udc) > 0 FROM UserDailyChallenge udc WHERE udc.user = :user AND udc.completed = true AND udc.challenge.challengeDate = CURRENT_DATE")
    boolean hasCompletedChallengeToday(@Param("user") User user);
    
    // Find top challenge performers
    @Query("SELECT udc.user, COUNT(udc) as completedCount FROM UserDailyChallenge udc WHERE udc.completed = true GROUP BY udc.user ORDER BY completedCount DESC")
    List<Object[]> findTopChallengePerformers();
    
    // Find user's challenge performance by type
    @Query("SELECT udc.challenge.type, COUNT(udc) as completedCount FROM UserDailyChallenge udc WHERE udc.user = :user AND udc.completed = true GROUP BY udc.challenge.type ORDER BY completedCount DESC")
    List<Object[]> getUserChallengeTypeStats(@Param("user") User user);
}
