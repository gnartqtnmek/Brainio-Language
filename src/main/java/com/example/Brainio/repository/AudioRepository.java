package com.example.Brainio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Audio;
import com.example.Brainio.entity.Language;

@Repository
public interface AudioRepository extends JpaRepository<Audio, Long> {
    
    // Find audio by language and type
    List<Audio> findByLanguageAndTypeAndIsActiveTrue(Language language, Audio.AudioType type);
    
    // Find audio by type only
    List<Audio> findByTypeAndIsActiveTrue(Audio.AudioType type);
    
    // Find audio by text content (for reusing existing audio)
    List<Audio> findByTextIgnoreCaseAndLanguageAndIsActiveTrue(String text, Language language);
    
    // Find audio by speaker type
    List<Audio> findByLanguageAndSpeakerAndIsActiveTrue(Language language, String speaker);
    
    // Find audio with duration in range
    @Query("SELECT a FROM Audio a WHERE a.duration BETWEEN :minDuration AND :maxDuration AND a.isActive = true")
    List<Audio> findByDurationRange(@Param("minDuration") Integer minDuration, @Param("maxDuration") Integer maxDuration);
    
    // Search audio by text content
    @Query("SELECT a FROM Audio a WHERE LOWER(a.text) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND a.isActive = true")
    List<Audio> searchByText(@Param("searchTerm") String searchTerm);
    
    // Count audio by language
    long countByLanguageAndIsActiveTrue(Language language);
    
    // Find random audio for practice
    @Query(value = "SELECT * FROM audios WHERE language_id = :languageId AND type = :type AND is_active = true ORDER BY RAND() LIMIT :limit", 
           nativeQuery = true)
    List<Audio> findRandomAudioForPractice(@Param("languageId") Long languageId, 
                                         @Param("type") String type, 
                                         @Param("limit") int limit);
}
