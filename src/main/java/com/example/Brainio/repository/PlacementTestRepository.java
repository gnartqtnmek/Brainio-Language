package com.example.Brainio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.PlacementTest;
import com.example.Brainio.entity.PlacementTest.TestType;

@Repository
public interface PlacementTestRepository extends JpaRepository<PlacementTest, Long> {
    
    // Find active tests by language
    List<PlacementTest> findByLanguageAndIsActiveTrueOrderByDifficultyLevel(Language language);
    
    // Find tests by type and language
    List<PlacementTest> findByLanguageAndTestTypeAndIsActiveTrueOrderByDifficultyLevel(Language language, TestType testType);
    
    // Find quick tests for initial assessment
    @Query("SELECT pt FROM PlacementTest pt WHERE pt.language = :language AND " +
           "pt.isActive = true AND (pt.testType = 'QUICK' OR pt.estimatedMinutes <= 10) " +
           "ORDER BY pt.estimatedMinutes ASC")
    List<PlacementTest> findQuickTests(@Param("language") Language language);
    
    // Find comprehensive tests
    @Query("SELECT pt FROM PlacementTest pt WHERE pt.language = :language AND " +
           "pt.testType = 'COMPREHENSIVE' AND pt.isActive = true " +
           "ORDER BY pt.difficultyLevel ASC")
    List<PlacementTest> findComprehensiveTests(@Param("language") Language language);
    
    // Find adaptive tests
    List<PlacementTest> findByLanguageAndTestTypeAndIsActiveTrue(Language language, TestType testType);
    
    // Find tests by difficulty level
    List<PlacementTest> findByLanguageAndDifficultyLevelAndIsActiveTrueOrderByCreatedAtDesc(
        Language language, Integer difficultyLevel);
    
    // Find most popular tests (by usage)
    @Query("SELECT pt FROM PlacementTest pt JOIN pt.results ptr " +
           "WHERE pt.language = :language AND pt.isActive = true " +
           "GROUP BY pt ORDER BY COUNT(ptr) DESC")
    List<PlacementTest> findMostPopularTests(@Param("language") Language language);
    
    // Count active tests by language
    @Query("SELECT COUNT(pt) FROM PlacementTest pt WHERE pt.language = :language AND pt.isActive = true")
    Long countActiveTestsByLanguage(@Param("language") Language language);
    
    // Find recommended test for user level
    @Query("SELECT pt FROM PlacementTest pt WHERE pt.language = :language AND " +
           "pt.isActive = true AND pt.difficultyLevel <= :maxLevel " +
           "ORDER BY pt.difficultyLevel DESC")
    Optional<PlacementTest> findRecommendedTest(@Param("language") Language language, 
                                              @Param("maxLevel") Integer maxLevel);
    
    // Find all test types available for language
    @Query("SELECT DISTINCT pt.testType FROM PlacementTest pt WHERE pt.language = :language AND pt.isActive = true")
    List<TestType> findAvailableTestTypes(@Param("language") Language language);
    
    // Search tests by title or description
    @Query("SELECT pt FROM PlacementTest pt WHERE pt.language = :language AND pt.isActive = true AND " +
           "(LOWER(pt.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(pt.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<PlacementTest> searchTests(@Param("language") Language language, @Param("searchTerm") String searchTerm);
}
