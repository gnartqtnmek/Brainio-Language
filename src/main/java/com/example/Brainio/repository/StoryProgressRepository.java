package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Story;
import com.example.Brainio.entity.StoryProgress;
import com.example.Brainio.entity.User;

@Repository
public interface StoryProgressRepository extends JpaRepository<StoryProgress, Long> {
    
    // Find user's progress for specific story
    Optional<StoryProgress> findByUserAndStory(User user, Story story);
    
    // Find all user's story progress
    List<StoryProgress> findByUserOrderByLastReadAtDesc(User user);
    
    // Find completed stories for user
    List<StoryProgress> findByUserAndCompletedTrueOrderByCompletedAtDesc(User user);
    
    // Find in-progress stories for user
    List<StoryProgress> findByUserAndCompletedFalseOrderByLastReadAtDesc(User user);
    
    // Find recently read stories
    List<StoryProgress> findByUserAndLastReadAtAfterOrderByLastReadAtDesc(User user, LocalDateTime since);
    
    // Count completed stories for user
    long countByUserAndCompletedTrue(User user);
    
    // Count total stories read (including incomplete)
    long countByUser(User user);
    
    // Find user's story progress within date range
    List<StoryProgress> findByUserAndLastReadAtBetween(User user, LocalDateTime startDate, LocalDateTime endDate);
    
    // Calculate user's total reading time
    @Query("SELECT COALESCE(SUM(sp.timeSpentMinutes), 0) FROM StoryProgress sp WHERE sp.user = :user")
    Integer getTotalReadingTime(@Param("user") User user);
    
    // Calculate user's average comprehension score
    @Query("SELECT AVG(sp.score) FROM StoryProgress sp WHERE sp.user = :user AND sp.completed = true AND sp.totalQuestions > 0")
    Double getAverageComprehensionScore(@Param("user") User user);
    
    // Find stories completed today
    @Query("SELECT sp FROM StoryProgress sp WHERE sp.user = :user AND sp.completed = true AND sp.completedAt >= :startOfDay AND sp.completedAt < :endOfDay")
    List<StoryProgress> findTodaysCompletedStories(@Param("user") User user, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    // Find user's best comprehension scores
    @Query("SELECT sp FROM StoryProgress sp WHERE sp.user = :user AND sp.completed = true ORDER BY sp.score DESC")
    List<StoryProgress> findBestComprehensionScores(@Param("user") User user);
    
    // Find users who completed specific story
    List<StoryProgress> findByStoryAndCompletedTrueOrderByCompletedAtAsc(Story story);
    
    // Find most active readers (users with most completed stories)
    @Query("SELECT sp.user, COUNT(sp) as storyCount FROM StoryProgress sp WHERE sp.completed = true GROUP BY sp.user ORDER BY storyCount DESC")
    List<Object[]> findTopReaders();
    
    // Calculate average reading speed (stories per day)
    @Query(value = """
        SELECT AVG(daily_stories) FROM (
            SELECT DATE(completed_at) as reading_date, COUNT(*) as daily_stories 
            FROM story_progress 
            WHERE user_id = :userId AND completed = true 
            GROUP BY DATE(completed_at)
        ) as daily_counts
        """, nativeQuery = true)
    Double getAverageStoriesPerDay(@Param("userId") Long userId);
    
    // Find user's reading streak (consecutive days with story completion)
    @Query(value = """
        SELECT COUNT(*) FROM (
            SELECT DATE(completed_at) as reading_date
            FROM story_progress 
            WHERE user_id = :userId AND completed = true 
            AND DATE(completed_at) <= CURRENT_DATE
            GROUP BY DATE(completed_at)
            HAVING COUNT(*) > 0
            ORDER BY reading_date DESC
        ) as consecutive_days
        """, nativeQuery = true)
    Integer getCurrentReadingStreak(@Param("userId") Long userId);
    
    // Check if user read any story today
    @Query("SELECT COUNT(sp) > 0 FROM StoryProgress sp WHERE sp.user = :user AND sp.lastReadAt >= :startOfDay AND sp.lastReadAt < :endOfDay")
    boolean hasReadStoryToday(@Param("user") User user, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
}
