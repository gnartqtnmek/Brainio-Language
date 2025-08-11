package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.SkillAssessment;
import com.example.Brainio.entity.SkillAssessment.SkillType;
import com.example.Brainio.entity.User;

@Repository
public interface SkillAssessmentRepository extends JpaRepository<SkillAssessment, Long> {
    
    // Find user's assessment for specific skill and language
    Optional<SkillAssessment> findByUserAndSkillTypeAndLanguage(User user, SkillType skillType, Language language);
    
    // Find all assessments for user and language
    List<SkillAssessment> findByUserAndLanguageOrderByProficiencyScoreDesc(User user, Language language);
    
    // Find all assessments for user
    List<SkillAssessment> findByUserOrderByUpdatedAtDesc(User user);
    
    // Find user's strongest skills
    @Query("SELECT sa FROM SkillAssessment sa WHERE sa.user = :user AND " +
           "sa.proficiencyScore >= 0.8 ORDER BY sa.proficiencyScore DESC")
    List<SkillAssessment> findStrongSkills(@Param("user") User user);
    
    // Find user's weakest skills
    @Query("SELECT sa FROM SkillAssessment sa WHERE sa.user = :user AND " +
           "sa.proficiencyScore < 0.6 ORDER BY sa.proficiencyScore ASC")
    List<SkillAssessment> findWeakSkills(@Param("user") User user);
    
    // Find skills by proficiency range
    List<SkillAssessment> findByUserAndProficiencyScoreBetween(User user, Double minScore, Double maxScore);
    
    // Find skills needing assessment (old or low confidence)
    @Query("SELECT sa FROM SkillAssessment sa WHERE sa.user = :user AND " +
           "(sa.confidence < 0.5 OR sa.lastAssessedAt < :threshold)")
    List<SkillAssessment> findSkillsNeedingAssessment(@Param("user") User user, 
                                                     @Param("threshold") LocalDateTime threshold);
    
    // Get average skill proficiency for user
    @Query("SELECT AVG(sa.proficiencyScore) FROM SkillAssessment sa WHERE sa.user = :user")
    Double getAverageSkillProficiency(@Param("user") User user);
    
    // Find users with specific skill proficiency
    @Query("SELECT sa.user FROM SkillAssessment sa WHERE sa.skillType = :skillType AND " +
           "sa.proficiencyScore >= :minScore")
    List<User> findUsersWithSkillProficiency(@Param("skillType") SkillType skillType, 
                                           @Param("minScore") Double minScore);
    
    // Count assessments by skill type
    @Query("SELECT sa.skillType, COUNT(sa) FROM SkillAssessment sa GROUP BY sa.skillType")
    List<Object[]> countAssessmentsBySkillType();
    
    // Find skill gaps (skills not assessed for user) - Note: This requires application-level logic
    // Cannot query enum values directly in HQL, so this method should be implemented in service layer
    // List<SkillType> findSkillGaps(@Param("user") User user, @Param("language") Language language);
    
    // Statistics - average proficiency by skill type
    @Query("SELECT sa.skillType, AVG(sa.proficiencyScore) FROM SkillAssessment sa " +
           "WHERE sa.language = :language GROUP BY sa.skillType")
    List<Object[]> getAverageProficiencyBySkillType(@Param("language") Language language);
    
    // Find recently improved skills
    @Query("SELECT sa FROM SkillAssessment sa WHERE sa.user = :user AND " +
           "sa.lastAssessedAt >= :since ORDER BY sa.lastAssessedAt DESC")
    List<SkillAssessment> findRecentlyImprovedSkills(@Param("user") User user, 
                                                   @Param("since") LocalDateTime since);
    
    // Bulk update assessment count
    @Query("UPDATE SkillAssessment sa SET sa.assessmentCount = sa.assessmentCount + 1, " +
           "sa.lastAssessedAt = :assessedAt WHERE sa.id = :assessmentId")
    void incrementAssessmentCount(@Param("assessmentId") Long assessmentId, 
                                 @Param("assessedAt") LocalDateTime assessedAt);
}
