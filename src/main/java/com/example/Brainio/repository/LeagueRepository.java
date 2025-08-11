package com.example.Brainio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.League;

@Repository
public interface LeagueRepository extends JpaRepository<League, Long> {
    
    // Find league by tier
    Optional<League> findByTierAndIsActiveTrue(League.LeagueTier tier);
    
    // Find all active leagues ordered by tier
    List<League> findByIsActiveTrueOrderByTierAsc();
    
    // Find leagues with available spots
    @Query("""
        SELECT l FROM League l 
        WHERE l.isActive = true 
        AND (SELECT COUNT(lp) FROM LeagueParticipation lp WHERE lp.league = l AND lp.status = 'ACTIVE') < l.maxMembers
        ORDER BY l.tier ASC
        """)
    List<League> findLeaguesWithSpace();
    
    // Find league suitable for user's points
    @Query("SELECT l FROM League l WHERE l.isActive = true AND l.minPoints <= :userPoints ORDER BY l.minPoints DESC")
    List<League> findSuitableLeagues(@Param("userPoints") Integer userPoints);
    
    // Find the highest league user qualifies for
    @Query("SELECT l FROM League l WHERE l.isActive = true AND l.minPoints <= :userPoints ORDER BY l.minPoints DESC LIMIT 1")
    Optional<League> findHighestQualifyingLeague(@Param("userPoints") Integer userPoints);
    
    // Count leagues by tier
    Long countByTierAndIsActiveTrue(League.LeagueTier tier);
    
    // Find leagues with specific member count range
    @Query("""
        SELECT l, COUNT(lp) as memberCount 
        FROM League l 
        LEFT JOIN LeagueParticipation lp ON l = lp.league AND lp.status = 'ACTIVE'
        WHERE l.isActive = true 
        GROUP BY l 
        HAVING COUNT(lp) BETWEEN :minMembers AND :maxMembers
        ORDER BY memberCount DESC
        """)
    List<Object[]> findLeaguesByMemberCountRange(@Param("minMembers") Long minMembers, @Param("maxMembers") Long maxMembers);
    
    // Find most populated leagues
    @Query("""
        SELECT l, COUNT(lp) as memberCount 
        FROM League l 
        LEFT JOIN LeagueParticipation lp ON l = lp.league AND lp.status = 'ACTIVE'
        WHERE l.isActive = true 
        GROUP BY l 
        ORDER BY memberCount DESC
        """)
    List<Object[]> findMostPopulatedLeagues();
    
    // Find leagues that need more members (below optimal capacity)
    @Query("""
        SELECT l 
        FROM League l 
        WHERE l.isActive = true 
        AND (SELECT COUNT(lp) FROM LeagueParticipation lp WHERE lp.league = l AND lp.status = 'ACTIVE') < (l.maxMembers * 0.7)
        ORDER BY l.tier ASC
        """)
    List<League> findLeaguesNeedingMembers();
    
    // Get league statistics
    @Query("""
        SELECT l.tier, COUNT(l) as leagueCount, 
               AVG(l.maxMembers) as avgMaxMembers,
               AVG(l.minPoints) as avgMinPoints
        FROM League l 
        WHERE l.isActive = true 
        GROUP BY l.tier 
        ORDER BY l.tier ASC
        """)
    List<Object[]> getLeagueStatistics();
    
    // Find next tier up from current tier
    @Query("SELECT l FROM League l WHERE l.isActive = true AND l.tier > :currentTier ORDER BY l.tier ASC LIMIT 1")
    Optional<League> findNextTierLeague(@Param("currentTier") League.LeagueTier currentTier);
    
    // Find next tier down from current tier
    @Query("SELECT l FROM League l WHERE l.isActive = true AND l.tier < :currentTier ORDER BY l.tier DESC LIMIT 1")
    Optional<League> findPreviousTierLeague(@Param("currentTier") League.LeagueTier currentTier);
    
    // Check if tier exists and is active
    boolean existsByTierAndIsActiveTrue(League.LeagueTier tier);
}
