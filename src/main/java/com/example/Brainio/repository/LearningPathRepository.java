package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.LearningPath;
import com.example.Brainio.entity.User;

@Repository
public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {
    
    // Find user's learning path for specific language
    Optional<LearningPath> findByUserAndLanguageAndIsActiveTrue(User user, Language language);
    
    // Find all active learning paths for user
    List<LearningPath> findByUserAndIsActiveTrueOrderByUpdatedAtDesc(User user);
    
    // Find learning paths that need adaptation (not updated recently)
    @Query("SELECT lp FROM LearningPath lp WHERE lp.isActive = true AND " +
           "(lp.lastAdaptedAt IS NULL OR lp.lastAdaptedAt < :threshold)")
    List<LearningPath> findPathsNeedingAdaptation(@Param("threshold") LocalDateTime threshold);
    
    // Find users ready for advancement
    @Query("SELECT lp FROM LearningPath lp WHERE lp.isActive = true AND " +
           "lp.currentProficiency >= 0.8 AND lp.completedLessons >= 5")
    List<LearningPath> findUsersReadyForAdvancement();
    
    // Find users needing review
    @Query("SELECT lp FROM LearningPath lp WHERE lp.isActive = true AND " +
           "lp.currentProficiency < 0.6")
    List<LearningPath> findUsersNeedingReview();
    
    // Find by difficulty level range
    List<LearningPath> findByDifficultyLevelBetween(Double minDifficulty, Double maxDifficulty);
    
    // Count active learning paths by language
    @Query("SELECT COUNT(lp) FROM LearningPath lp WHERE lp.language = :language AND lp.isActive = true")
    Long countActivePathsByLanguage(@Param("language") Language language);
    
    // Find most successful learning paths (high proficiency)
    @Query("SELECT lp FROM LearningPath lp WHERE lp.isActive = true AND " +
           "lp.currentProficiency >= :minProficiency ORDER BY lp.currentProficiency DESC")
    List<LearningPath> findSuccessfulPaths(@Param("minProficiency") Double minProficiency);
    
    // Find learning paths by next recommended action
    List<LearningPath> findByNextRecommendedActionAndIsActiveTrue(String action);
    
    // Statistics query - average proficiency by language
    @Query("SELECT lp.language.name, AVG(lp.currentProficiency) FROM LearningPath lp " +
           "WHERE lp.isActive = true GROUP BY lp.language.name")
    List<Object[]> getAverageProficiencyByLanguage();
    
    // Find stale learning paths (not updated in specified days)
    @Query("SELECT lp FROM LearningPath lp WHERE lp.isActive = true AND " +
           "lp.updatedAt < :cutoffDate")
    List<LearningPath> findStalePaths(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Update proficiency for specific path
    @Query("UPDATE LearningPath lp SET lp.currentProficiency = :proficiency, " +
           "lp.lastAdaptedAt = :adaptedAt WHERE lp.id = :pathId")
    void updateProficiency(@Param("pathId") Long pathId, 
                          @Param("proficiency") Double proficiency, 
                          @Param("adaptedAt") LocalDateTime adaptedAt);
}
