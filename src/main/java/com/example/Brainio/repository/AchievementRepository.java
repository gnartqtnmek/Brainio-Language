package com.example.Brainio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Achievement;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    
    // Find all active achievements
    List<Achievement> findByIsActiveTrueOrderByTypeAscRequirementAsc();
    
    // Find achievements by type
    List<Achievement> findByTypeAndIsActiveTrueOrderByRequirementAsc(Achievement.AchievementType type);
    
    // Find achievements within requirement range
    @Query("SELECT a FROM Achievement a WHERE a.requirement BETWEEN :minReq AND :maxReq AND a.isActive = true ORDER BY a.requirement ASC")
    List<Achievement> findByRequirementRange(@Param("minReq") Integer minRequirement, @Param("maxReq") Integer maxRequirement);
    
    // Find beginner achievements (low requirements)
    @Query("SELECT a FROM Achievement a WHERE a.requirement <= :maxReq AND a.isActive = true ORDER BY a.requirement ASC")
    List<Achievement> findBeginnerAchievements(@Param("maxReq") Integer maxRequirement);
    
    // Search achievements by name or description
    @Query("SELECT a FROM Achievement a WHERE (LOWER(a.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(a.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND a.isActive = true")
    List<Achievement> searchAchievements(@Param("searchTerm") String searchTerm);
    
    // Count achievements by type
    long countByTypeAndIsActiveTrue(Achievement.AchievementType type);
    
    // Find achievements by badge color
    List<Achievement> findByBadgeColorAndIsActiveTrueOrderByRequirementAsc(String badgeColor);
}
