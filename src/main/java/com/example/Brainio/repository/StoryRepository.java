package com.example.Brainio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.Story;

@Repository
public interface StoryRepository extends JpaRepository<Story, Long> {
    
    // Find stories by language
    List<Story> findByLanguageAndIsActiveTrueOrderByDifficultyAsc(Language language);
    
    // Find stories by difficulty
    List<Story> findByDifficultyAndIsActiveTrueOrderByCreatedAtDesc(Integer difficulty);
    
    // Find featured stories
    List<Story> findByIsFeaturedTrueAndIsActiveTrueOrderByCreatedAtDesc();
    
    // Find stories by type
    List<Story> findByTypeAndIsActiveTrueOrderByDifficultyAsc(Story.StoryType type);
    
    // Find stories by language and difficulty
    List<Story> findByLanguageAndDifficultyAndIsActiveTrueOrderByCreatedAtDesc(Language language, Integer difficulty);
    
    // Search stories by title or description
    @Query("SELECT s FROM Story s WHERE (LOWER(s.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(s.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND s.isActive = true ORDER BY s.difficulty ASC")
    List<Story> searchStories(@Param("searchTerm") String searchTerm);
    
    // Find stories within time range
    @Query("SELECT s FROM Story s WHERE s.estimatedMinutes BETWEEN :minMinutes AND :maxMinutes AND s.isActive = true ORDER BY s.estimatedMinutes ASC")
    List<Story> findByReadingTimeRange(@Param("minMinutes") Integer minMinutes, @Param("maxMinutes") Integer maxMinutes);
    
    // Find beginner stories (difficulty 1-2)
    @Query("SELECT s FROM Story s WHERE s.difficulty <= 2 AND s.isActive = true ORDER BY s.difficulty ASC, s.createdAt DESC")
    List<Story> findBeginnerStories();
    
    // Find advanced stories (difficulty 4-5)
    @Query("SELECT s FROM Story s WHERE s.difficulty >= 4 AND s.isActive = true ORDER BY s.difficulty ASC, s.createdAt DESC")
    List<Story> findAdvancedStories();
    
    // Find popular stories (most completed)
    @Query(value = """
        SELECT s.* FROM stories s 
        LEFT JOIN story_progress sp ON s.id = sp.story_id 
        WHERE s.is_active = true 
        GROUP BY s.id 
        ORDER BY COUNT(sp.id) DESC
        """, nativeQuery = true)
    List<Story> findPopularStories();
    
    // Find recently added stories
    @Query("SELECT s FROM Story s WHERE s.isActive = true ORDER BY s.createdAt DESC")
    List<Story> findRecentStories();
    
    // Find all active stories ordered by creation date
    List<Story> findByIsActiveTrueOrderByCreatedAtDesc();
    
    // Count stories by language
    long countByLanguageAndIsActiveTrue(Language language);
    
    // Find random stories for recommendations
    @Query(value = "SELECT * FROM stories WHERE language_id = :languageId AND is_active = true ORDER BY RAND() LIMIT :limit", 
           nativeQuery = true)
    List<Story> findRandomStoriesForLanguage(@Param("languageId") Long languageId, @Param("limit") int limit);
}
