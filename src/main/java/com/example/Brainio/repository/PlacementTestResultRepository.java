package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.PlacementTest;
import com.example.Brainio.entity.PlacementTestResult;
import com.example.Brainio.entity.PlacementTestResult.ProficiencyRating;
import com.example.Brainio.entity.User;

@Repository
public interface PlacementTestResultRepository extends JpaRepository<PlacementTestResult, Long> {
    
    // Find user's test results
    List<PlacementTestResult> findByUserOrderByTakenAtDesc(User user);
    
    // Find user's results for specific language
    @Query("SELECT ptr FROM PlacementTestResult ptr JOIN ptr.placementTest pt " +
           "WHERE ptr.user = :user AND pt.language = :language " +
           "ORDER BY ptr.takenAt DESC")
    List<PlacementTestResult> findByUserAndLanguageOrderByTakenAtDesc(@Param("user") User user, 
                                                                     @Param("language") Language language);
    
    // Find user's latest result for language
    @Query("SELECT ptr FROM PlacementTestResult ptr JOIN ptr.placementTest pt " +
           "WHERE ptr.user = :user AND pt.language = :language AND ptr.isCompleted = true " +
           "ORDER BY ptr.completedAt DESC")
    Optional<PlacementTestResult> findLatestCompletedResult(@Param("user") User user, 
                                                           @Param("language") Language language);
    
    // Find user's best score for language
    @Query("SELECT ptr FROM PlacementTestResult ptr JOIN ptr.placementTest pt " +
           "WHERE ptr.user = :user AND pt.language = :language AND ptr.isCompleted = true " +
           "ORDER BY ptr.overallScore DESC")
    Optional<PlacementTestResult> findBestResult(@Param("user") User user, 
                                               @Param("language") Language language);
    
    // Find completed results for specific test
    List<PlacementTestResult> findByPlacementTestAndIsCompletedTrueOrderByOverallScoreDesc(PlacementTest test);
    
    // Find results by proficiency rating
    @Query("SELECT ptr FROM PlacementTestResult ptr JOIN ptr.placementTest pt " +
           "WHERE pt.language = :language AND ptr.rating = :rating AND ptr.isCompleted = true")
    List<PlacementTestResult> findByLanguageAndRating(@Param("language") Language language, 
                                                    @Param("rating") ProficiencyRating rating);
    
    // Find high-performing users
    @Query("SELECT ptr FROM PlacementTestResult ptr WHERE ptr.overallScore >= :minScore " +
           "AND ptr.isCompleted = true ORDER BY ptr.overallScore DESC")
    List<PlacementTestResult> findHighPerformers(@Param("minScore") Double minScore);
    
    // Check if user has taken test recently
    @Query("SELECT COUNT(ptr) > 0 FROM PlacementTestResult ptr " +
           "WHERE ptr.user = :user AND ptr.placementTest = :test AND ptr.takenAt >= :since")
    boolean hasUserTakenTestRecently(@Param("user") User user, 
                                   @Param("test") PlacementTest test, 
                                   @Param("since") LocalDateTime since);
    
    // Get average score for test
    @Query("SELECT AVG(ptr.overallScore) FROM PlacementTestResult ptr " +
           "WHERE ptr.placementTest = :test AND ptr.isCompleted = true")
    Double getAverageScoreForTest(@Param("test") PlacementTest test);
    
    // Count results by proficiency rating
    @Query("SELECT ptr.rating, COUNT(ptr) FROM PlacementTestResult ptr " +
           "WHERE ptr.placementTest = :test AND ptr.isCompleted = true GROUP BY ptr.rating")
    List<Object[]> countResultsByRating(@Param("test") PlacementTest test);
    
    // Find users who might need retesting
    @Query("SELECT ptr FROM PlacementTestResult ptr WHERE ptr.isCompleted = true AND " +
           "(ptr.overallScore < 30.0 OR ptr.completedAt < :cutoffDate)")
    List<PlacementTestResult> findUsersNeedingRetest(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Get completion rate for test
    @Query("SELECT COUNT(CASE WHEN ptr.isCompleted = true THEN 1 END) * 100.0 / COUNT(ptr) " +
           "FROM PlacementTestResult ptr WHERE ptr.placementTest = :test")
    Double getCompletionRateForTest(@Param("test") PlacementTest test);
    
    // Find recent incomplete results
    @Query("SELECT ptr FROM PlacementTestResult ptr WHERE ptr.user = :user AND " +
           "ptr.isCompleted = false AND ptr.takenAt >= :since")
    List<PlacementTestResult> findRecentIncompleteResults(@Param("user") User user, 
                                                         @Param("since") LocalDateTime since);
    
    // Statistics - average score by language
    @Query("SELECT pt.language.name, AVG(ptr.overallScore) FROM PlacementTestResult ptr " +
           "JOIN ptr.placementTest pt WHERE ptr.isCompleted = true " +
           "GROUP BY pt.language.name")
    List<Object[]> getAverageScoresByLanguage();
    
    // Find improving users (comparing latest vs previous results)
    @Query("SELECT ptr1.user FROM PlacementTestResult ptr1 JOIN PlacementTestResult ptr2 ON ptr1.user = ptr2.user " +
           "JOIN ptr1.placementTest pt1 JOIN ptr2.placementTest pt2 ON pt1.language = pt2.language " +
           "WHERE ptr1.isCompleted = true AND ptr2.isCompleted = true AND " +
           "ptr1.completedAt > ptr2.completedAt AND ptr1.overallScore > ptr2.overallScore")
    List<User> findImprovingUsers();
}
