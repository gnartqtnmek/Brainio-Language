package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.AdaptiveRecommendation;
import com.example.Brainio.entity.AdaptiveRecommendation.RecommendationType;
import com.example.Brainio.entity.User;

@Repository
public interface AdaptiveRecommendationRepository extends JpaRepository<AdaptiveRecommendation, Long> {
    
    // Find active recommendations for user
    List<AdaptiveRecommendation> findByUserAndIsActiveTrueOrderByPriorityAscCreatedAtDesc(User user);
    
    // Find high priority recommendations
    @Query("SELECT ar FROM AdaptiveRecommendation ar WHERE ar.user = :user AND " +
           "ar.isActive = true AND ar.priority <= 3 ORDER BY ar.priority ASC")
    List<AdaptiveRecommendation> findHighPriorityRecommendations(@Param("user") User user);
    
    // Find recommendations by type
    List<AdaptiveRecommendation> findByUserAndTypeAndIsActiveTrueOrderByPriorityAsc(User user, RecommendationType type);
    
    // Find unacted recommendations
    List<AdaptiveRecommendation> findByUserAndActedFalseAndIsActiveTrueOrderByPriorityAsc(User user);
    
    // Find recommendations by confidence level
    @Query("SELECT ar FROM AdaptiveRecommendation ar WHERE ar.user = :user AND " +
           "ar.isActive = true AND ar.confidence >= :minConfidence ORDER BY ar.confidence DESC")
    List<AdaptiveRecommendation> findHighConfidenceRecommendations(@Param("user") User user, 
                                                                   @Param("minConfidence") Double minConfidence);
    
    // Find expired recommendations
    @Query("SELECT ar FROM AdaptiveRecommendation ar WHERE ar.isActive = true AND " +
           "ar.expiresAt IS NOT NULL AND ar.expiresAt < :now")
    List<AdaptiveRecommendation> findExpiredRecommendations(@Param("now") LocalDateTime now);
    
    // Count recommendations by type for user
    @Query("SELECT ar.type, COUNT(ar) FROM AdaptiveRecommendation ar WHERE ar.user = :user " +
           "AND ar.isActive = true GROUP BY ar.type")
    List<Object[]> countRecommendationsByType(@Param("user") User user);
    
    // Find recommendations for specific target
    List<AdaptiveRecommendation> findByUserAndTargetIdAndIsActiveTrue(User user, Long targetId);
    
    // Find recent recommendations
    @Query("SELECT ar FROM AdaptiveRecommendation ar WHERE ar.user = :user AND " +
           "ar.createdAt >= :since ORDER BY ar.createdAt DESC")
    List<AdaptiveRecommendation> findRecentRecommendations(@Param("user") User user, 
                                                          @Param("since") LocalDateTime since);
    
    // Statistics - recommendation effectiveness
    @Query("SELECT ar.type, COUNT(ar), AVG(CASE WHEN ar.acted = true THEN 1.0 ELSE 0.0 END) " +
           "FROM AdaptiveRecommendation ar GROUP BY ar.type")
    List<Object[]> getRecommendationEffectiveness();
    
    // Mark recommendations as expired
    @Query("UPDATE AdaptiveRecommendation ar SET ar.isActive = false WHERE " +
           "ar.expiresAt IS NOT NULL AND ar.expiresAt < :now")
    void markExpiredRecommendations(@Param("now") LocalDateTime now);
    
    // Clean up old acted recommendations
    @Query("DELETE FROM AdaptiveRecommendation ar WHERE ar.acted = true AND " +
           "ar.actedAt < :cutoffDate")
    void cleanupOldActedRecommendations(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Find users with similar recommendation patterns
    @Query("SELECT ar.user FROM AdaptiveRecommendation ar WHERE ar.type = :type AND " +
           "ar.acted = true GROUP BY ar.user HAVING COUNT(ar) >= :minCount")
    List<User> findUsersWithSimilarPatterns(@Param("type") RecommendationType type, 
                                           @Param("minCount") Long minCount);
    
    // Get top recommendations for user (limited)
    @Query("SELECT ar FROM AdaptiveRecommendation ar WHERE ar.user = :user AND " +
           "ar.isActive = true ORDER BY ar.priority ASC, ar.confidence DESC")
    List<AdaptiveRecommendation> findTopRecommendations(@Param("user") User user);
    
    // Update recommendation priority
    @Query("UPDATE AdaptiveRecommendation ar SET ar.priority = :priority WHERE ar.id = :id")
    void updatePriority(@Param("id") Long id, @Param("priority") Integer priority);
    
    // Check if similar recommendation exists
    @Query("SELECT COUNT(ar) > 0 FROM AdaptiveRecommendation ar WHERE ar.user = :user AND " +
           "ar.type = :type AND ar.targetId = :targetId AND ar.isActive = true")
    boolean existsSimilarRecommendation(@Param("user") User user, 
                                       @Param("type") RecommendationType type, 
                                       @Param("targetId") Long targetId);
}
