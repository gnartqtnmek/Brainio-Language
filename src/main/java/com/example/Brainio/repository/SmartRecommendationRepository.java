package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.SmartRecommendation;
import com.example.Brainio.entity.SmartRecommendation.RecommendationCategory;
import com.example.Brainio.entity.SmartRecommendation.RecommendationEngine;
import com.example.Brainio.entity.User;

@Repository
public interface SmartRecommendationRepository extends JpaRepository<SmartRecommendation, Long> {
    
    // Find active recommendations for user
    List<SmartRecommendation> findByUserAndIsActiveTrueOrderByPriorityAscRelevanceScoreDesc(User user);
    
    // Find unseen recommendations
    List<SmartRecommendation> findByUserAndIsActiveTrueAndHasBeenSeenFalseOrderByPriorityAsc(User user);
    
    // Find high priority recommendations
    @Query("SELECT sr FROM SmartRecommendation sr WHERE sr.user = :user AND " +
           "sr.isActive = true AND sr.priority <= 3 ORDER BY sr.priority ASC")
    List<SmartRecommendation> findHighPriorityRecommendations(@Param("user") User user);
    
    // Find recommendations by category
    List<SmartRecommendation> findByUserAndCategoryAndIsActiveTrueOrderByRelevanceScoreDesc(
        User user, RecommendationCategory category);
    
    // Find high confidence recommendations
    @Query("SELECT sr FROM SmartRecommendation sr WHERE sr.user = :user AND " +
           "sr.isActive = true AND sr.confidence >= :minConfidence " +
           "ORDER BY sr.confidence DESC")
    List<SmartRecommendation> findHighConfidenceRecommendations(@Param("user") User user, 
                                                               @Param("minConfidence") Double minConfidence);
    
    // Find personalized recommendations
    List<SmartRecommendation> findByUserAndIsPersonalizedTrueAndIsActiveTrueOrderByRelevanceScoreDesc(User user);
    
    // Find expired recommendations
    @Query("SELECT sr FROM SmartRecommendation sr WHERE sr.isActive = true AND " +
           "sr.expiresAt IS NOT NULL AND sr.expiresAt < :now")
    List<SmartRecommendation> findExpiredRecommendations(@Param("now") LocalDateTime now);
    
    // Find recommendations by engine type
    List<SmartRecommendation> findByUserAndEngineAndIsActiveTrueOrderByConfidenceDesc(
        User user, RecommendationEngine engine);
    
    // Count recommendations by category
    @Query("SELECT sr.category, COUNT(sr) FROM SmartRecommendation sr WHERE sr.user = :user " +
           "AND sr.isActive = true GROUP BY sr.category")
    List<Object[]> countRecommendationsByCategory(@Param("user") User user);
    
    // Find clicked recommendations
    List<SmartRecommendation> findByUserAndHasBeenClickedTrueOrderByClickedAtDesc(User user);
    
    // Find dismissed recommendations
    List<SmartRecommendation> findByUserAndHasBeenDismissedTrueOrderByDismissedAtDesc(User user);
    
    // Get engagement statistics
    @Query("SELECT sr.category, " +
           "COUNT(sr), " +
           "SUM(CASE WHEN sr.hasBeenSeen = true THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN sr.hasBeenClicked = true THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN sr.hasBeenDismissed = true THEN 1 ELSE 0 END) " +
           "FROM SmartRecommendation sr WHERE sr.user = :user " +
           "GROUP BY sr.category")
    List<Object[]> getEngagementStatistics(@Param("user") User user);
    
    // Find most effective recommendations
    @Query("SELECT sr FROM SmartRecommendation sr WHERE sr.hasBeenClicked = true AND " +
           "sr.confidence >= 0.7 ORDER BY sr.relevanceScore DESC")
    List<SmartRecommendation> findMostEffectiveRecommendations();
    
    // Check if similar recommendation exists
    @Query("SELECT COUNT(sr) > 0 FROM SmartRecommendation sr WHERE sr.user = :user AND " +
           "sr.targetType = :targetType AND sr.targetId = :targetId AND sr.isActive = true")
    boolean existsSimilarRecommendation(@Param("user") User user, 
                                       @Param("targetType") String targetType, 
                                       @Param("targetId") Long targetId);
    
    // Find recommendations for specific target
    List<SmartRecommendation> findByUserAndTargetTypeAndTargetIdAndIsActiveTrue(
        User user, String targetType, Long targetId);
    
    // Get recommendation performance by engine
    @Query("SELECT sr.engine, COUNT(sr), AVG(sr.confidence), " +
           "SUM(CASE WHEN sr.hasBeenClicked = true THEN 1 ELSE 0 END) * 100.0 / COUNT(sr) " +
           "FROM SmartRecommendation sr GROUP BY sr.engine")
    List<Object[]> getPerformanceByEngine();
    
    // Clean up old recommendations
    @Query("DELETE FROM SmartRecommendation sr WHERE sr.isActive = false AND " +
           "sr.createdAt < :cutoffDate")
    void cleanupOldRecommendations(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Mark expired recommendations as inactive
    @Query("UPDATE SmartRecommendation sr SET sr.isActive = false WHERE " +
           "sr.expiresAt IS NOT NULL AND sr.expiresAt < :now")
    void markExpiredRecommendations(@Param("now") LocalDateTime now);
}
