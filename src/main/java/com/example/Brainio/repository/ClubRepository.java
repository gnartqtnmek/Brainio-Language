package com.example.Brainio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.User;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {
    
    // Find clubs by creator
    List<Club> findByCreatorAndIsActiveTrueOrderByCreatedAtDesc(User creator);
    
    // Find clubs by language
    List<Club> findByLanguageAndIsActiveTrueOrderByMemberCountDesc(Language language);
    
    // Find clubs by type
    List<Club> findByTypeAndIsActiveTrueOrderByMemberCountDesc(Club.ClubType type);
    
    // Find clubs by privacy setting
    List<Club> findByPrivacyAndIsActiveTrueOrderByMemberCountDesc(Club.ClubPrivacy privacy);
    
    // Find public clubs (anyone can join)
    List<Club> findByPrivacyAndIsActiveTrueOrderByTotalPointsDesc(Club.ClubPrivacy privacy);
    
    // Search clubs by name or description
    @Query("SELECT c FROM Club c WHERE (LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND c.isActive = true ORDER BY c.memberCount DESC")
    List<Club> searchClubs(@Param("searchTerm") String searchTerm);
    
    // Find clubs with available spots
    @Query("SELECT c FROM Club c WHERE c.memberCount < c.maxMembers AND c.isActive = true ORDER BY c.memberCount DESC")
    List<Club> findClubsWithSpace();
    
    // Find clubs by member count range
    @Query("SELECT c FROM Club c WHERE c.memberCount BETWEEN :minMembers AND :maxMembers AND c.isActive = true ORDER BY c.memberCount DESC")
    List<Club> findClubsByMemberRange(@Param("minMembers") Integer minMembers, @Param("maxMembers") Integer maxMembers);
    
    // Find popular clubs (by total points)
    List<Club> findByIsActiveTrueOrderByTotalPointsDesc();
    
    // Find active clubs (by recent activity)
    @Query("SELECT c FROM Club c WHERE c.isActive = true ORDER BY c.updatedAt DESC")
    List<Club> findMostActiveClubs();
    
    // Find clubs that met their weekly goal
    @Query("SELECT c FROM Club c WHERE c.currentWeeklyPoints >= c.weeklyGoal AND c.isActive = true ORDER BY c.currentWeeklyPoints DESC")
    List<Club> findClubsWithGoalMet();
    
    // Find clubs user is a member of
    @Query("SELECT cm.club FROM ClubMembership cm WHERE cm.user = :user AND cm.status = 'ACTIVE' ORDER BY cm.joinedAt DESC")
    List<Club> findUserClubs(@Param("user") User user);
    
    // Find clubs user can join (not a member, has space, public or request-based)
    @Query("""
        SELECT c FROM Club c 
        WHERE c.isActive = true 
        AND c.memberCount < c.maxMembers 
        AND c.privacy IN ('PUBLIC', 'REQUEST')
        AND c.id NOT IN (
            SELECT cm.club.id FROM ClubMembership cm 
            WHERE cm.user = :user AND cm.status IN ('ACTIVE', 'PENDING')
        )
        ORDER BY c.memberCount DESC
        """)
    List<Club> findJoinableClubs(@Param("user") User user);
    
    // Count clubs by type
    Long countByTypeAndIsActiveTrue(Club.ClubType type);
    
    // Count clubs by language
    Long countByLanguageAndIsActiveTrue(Language language);
    
    // Find top performing clubs this week
    List<Club> findTop10ByIsActiveTrueOrderByCurrentWeeklyPointsDesc();
    
    // Find clubs created in the last N days
    @Query("SELECT c FROM Club c WHERE c.createdAt >= :sinceDate AND c.isActive = true ORDER BY c.createdAt DESC")
    List<Club> findRecentClubs(@Param("sinceDate") java.time.LocalDateTime sinceDate);
    
    // Find clubs recommended for user (based on language and current level)
    @Query("""
        SELECT c FROM Club c 
        WHERE c.isActive = true 
        AND c.memberCount < c.maxMembers 
        AND (c.language = :userLanguage OR c.language IS NULL)
        AND c.privacy = 'PUBLIC'
        AND c.id NOT IN (
            SELECT cm.club.id FROM ClubMembership cm 
            WHERE cm.user = :user
        )
        ORDER BY c.memberCount DESC
        """)
    List<Club> findRecommendedClubs(@Param("user") User user, @Param("userLanguage") Language userLanguage);
    
    // Find clubs with similar interests (same language or type)
    @Query("""
        SELECT c FROM Club c 
        WHERE c.isActive = true 
        AND (c.language = :language OR c.type = :type)
        AND c.id != :excludeClubId
        ORDER BY c.memberCount DESC
        """)
    List<Club> findSimilarClubs(@Param("language") Language language, @Param("type") Club.ClubType type, @Param("excludeClubId") Long excludeClubId);
    
    // Find all active clubs ordered by member count (for ClubService)
    List<Club> findByIsActiveTrueOrderByMemberCountDesc();
    
    // Find all active clubs ordered by creation date (for ClubService)  
    List<Club> findByIsActiveTrueOrderByCreatedAtAsc();
}
