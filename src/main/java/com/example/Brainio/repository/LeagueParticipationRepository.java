package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.League;
import com.example.Brainio.entity.LeagueParticipation;
import com.example.Brainio.entity.User;

@Repository
public interface LeagueParticipationRepository extends JpaRepository<LeagueParticipation, Long> {
    
    // Find user's current league participation
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.user = :user AND lp.status = 'ACTIVE' ORDER BY lp.weekStart DESC LIMIT 1")
    Optional<LeagueParticipation> findCurrentParticipation(@Param("user") User user);
    
    // Find user's participation in specific league for current week
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.user = :user AND lp.league = :league AND lp.weekStart <= :now AND lp.weekEnd > :now")
    Optional<LeagueParticipation> findCurrentWeekParticipation(@Param("user") User user, @Param("league") League league, @Param("now") LocalDateTime now);
    
    // Find all participants in a league for current week
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.league = :league AND lp.status = 'ACTIVE' AND lp.weekStart <= :now AND lp.weekEnd > :now ORDER BY lp.weeklyPoints DESC, lp.lastActiveAt DESC")
    List<LeagueParticipation> findCurrentWeekParticipants(@Param("league") League league, @Param("now") LocalDateTime now);
    
    // Find user's league history
    List<LeagueParticipation> findByUserOrderByWeekStartDesc(User user);
    
    // Find user's completed participations
    List<LeagueParticipation> findByUserAndStatusInOrderByWeekStartDesc(User user, List<LeagueParticipation.ParticipationStatus> statuses);
    
    // Find participants who should be promoted (top N)
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.league = :league AND lp.status = 'COMPLETED' AND lp.weekStart = :weekStart ORDER BY lp.weeklyPoints DESC")
    List<LeagueParticipation> findParticipantsForPromotion(@Param("league") League league, @Param("weekStart") LocalDateTime weekStart);
    
    // Find participants who should be relegated (bottom N)
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.league = :league AND lp.status = 'COMPLETED' AND lp.weekStart = :weekStart ORDER BY lp.weeklyPoints ASC")
    List<LeagueParticipation> findParticipantsForRelegation(@Param("league") League league, @Param("weekStart") LocalDateTime weekStart);
    
    // Find league leaderboard for specific week
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.league = :league AND lp.weekStart = :weekStart ORDER BY lp.weeklyPoints DESC, lp.lastActiveAt DESC")
    List<LeagueParticipation> findLeaderboard(@Param("league") League league, @Param("weekStart") LocalDateTime weekStart);
    
    // Count active participants in league for current week
    @Query("SELECT COUNT(lp) FROM LeagueParticipation lp WHERE lp.league = :league AND lp.status = 'ACTIVE' AND lp.weekStart <= :now AND lp.weekEnd > :now")
    Long countCurrentParticipants(@Param("league") League league, @Param("now") LocalDateTime now);
    
    // Find user's rank in current league
    @Query("SELECT COUNT(lp) + 1 FROM LeagueParticipation lp WHERE lp.league = :league AND lp.status = 'ACTIVE' AND lp.weekStart <= :now AND lp.weekEnd > :now AND lp.weeklyPoints > :userPoints")
    Integer getUserRankInLeague(@Param("league") League league, @Param("userPoints") Integer userPoints, @Param("now") LocalDateTime now);
    
    // Find participations that ended (week completed)
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.status = 'ACTIVE' AND lp.weekEnd <= :now")
    List<LeagueParticipation> findCompletedWeeks(@Param("now") LocalDateTime now);
    
    // Find most successful participants (most promotions)
    @Query("SELECT lp.user, COUNT(lp) as promotionCount FROM LeagueParticipation lp WHERE lp.result = 'PROMOTED' GROUP BY lp.user ORDER BY promotionCount DESC")
    List<Object[]> findMostPromotedUsers();
    
    // Find Diamond League winners
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.result = 'DIAMOND_WINNER' ORDER BY lp.weekStart DESC")
    List<LeagueParticipation> findDiamondWinners();
    
    // Find user's best performances
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.user = :user ORDER BY lp.weeklyPoints DESC")
    List<LeagueParticipation> findUserBestPerformances(@Param("user") User user);
    
    // Calculate user's average weekly points
    @Query("SELECT AVG(lp.weeklyPoints) FROM LeagueParticipation lp WHERE lp.user = :user AND lp.status != 'ACTIVE'")
    Double getUserAverageWeeklyPoints(@Param("user") User user);
    
    // Find users in same league as user (current week)
    @Query("""
        SELECT lp2 FROM LeagueParticipation lp1, LeagueParticipation lp2 
        WHERE lp1.user = :user AND lp1.status = 'ACTIVE' 
        AND lp2.league = lp1.league AND lp2.status = 'ACTIVE'
        AND lp1.weekStart = lp2.weekStart
        AND lp2.user != :user
        ORDER BY lp2.weeklyPoints DESC
        """)
    List<LeagueParticipation> findUsersInSameLeague(@Param("user") User user);
    
    // Find users close to user's rank (±5 positions)
    @Query("""
        SELECT lp FROM LeagueParticipation lp 
        WHERE lp.league = :league AND lp.status = 'ACTIVE' 
        AND lp.weekStart <= :now AND lp.weekEnd > :now
        AND lp.currentRank BETWEEN :minRank AND :maxRank
        ORDER BY lp.currentRank ASC
        """)
    List<LeagueParticipation> findUsersNearRank(@Param("league") League league, @Param("minRank") Integer minRank, @Param("maxRank") Integer maxRank, @Param("now") LocalDateTime now);
    
    // Find participations that need rank update
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.status = 'ACTIVE' AND lp.lastActiveAt >= :sinceUpdate ORDER BY lp.league.id, lp.weeklyPoints DESC")
    List<LeagueParticipation> findParticipationsNeedingRankUpdate(@Param("sinceUpdate") LocalDateTime sinceUpdate);
    
    // Count user's league participations
    Long countByUser(User user);
    
    // Count user's promotions
    Long countByUserAndResult(User user, LeagueParticipation.WeeklyResult result);
    
    // Find inactive participants (haven't gained points recently)
    @Query("SELECT lp FROM LeagueParticipation lp WHERE lp.status = 'ACTIVE' AND lp.lastActiveAt < :cutoffDate")
    List<LeagueParticipation> findInactiveParticipants(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Get league participation statistics
    @Query("""
        SELECT lp.league.tier, COUNT(lp) as participationCount,
               AVG(lp.weeklyPoints) as avgPoints,
               MAX(lp.weeklyPoints) as maxPoints
        FROM LeagueParticipation lp 
        WHERE lp.status != 'ACTIVE'
        GROUP BY lp.league.tier 
        ORDER BY lp.league.tier ASC
        """)
    List<Object[]> getLeagueStatistics();
}
