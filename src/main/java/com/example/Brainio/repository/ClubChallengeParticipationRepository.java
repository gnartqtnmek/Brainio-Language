package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.ClubChallenge;
import com.example.Brainio.entity.ClubChallengeParticipation;
import com.example.Brainio.entity.User;

@Repository
public interface ClubChallengeParticipationRepository extends JpaRepository<ClubChallengeParticipation, Long> {
    
    // Find user's participation in specific challenge
    Optional<ClubChallengeParticipation> findByUserAndChallenge(User user, ClubChallenge challenge);
    
    // Find all participations for a challenge
    List<ClubChallengeParticipation> findByChallengeOrderByCurrentProgressDesc(ClubChallenge challenge);
    
    // Find active participations for a challenge
    List<ClubChallengeParticipation> findByChallengeAndStatusOrderByCurrentProgressDesc(ClubChallenge challenge, ClubChallengeParticipation.ParticipationStatus status);
    
    // Find user's participations
    List<ClubChallengeParticipation> findByUserOrderByJoinedAtDesc(User user);
    
    // Find user's active participations
    List<ClubChallengeParticipation> findByUserAndStatusOrderByJoinedAtDesc(User user, ClubChallengeParticipation.ParticipationStatus status);
    
    // Find completed participations for user
    List<ClubChallengeParticipation> findByUserAndCompletedTrueOrderByCompletedAtDesc(User user);
    
    // Find leaderboard for challenge
    @Query("SELECT ccp FROM ClubChallengeParticipation ccp WHERE ccp.challenge = :challenge AND ccp.status = 'ACTIVE' ORDER BY ccp.currentProgress DESC, ccp.lastActiveAt DESC")
    List<ClubChallengeParticipation> findChallengeLeaderboard(@Param("challenge") ClubChallenge challenge);
    
    // Find user's rank in challenge
    @Query("SELECT COUNT(ccp) + 1 FROM ClubChallengeParticipation ccp WHERE ccp.challenge = :challenge AND ccp.status = 'ACTIVE' AND ccp.currentProgress > :userProgress")
    Integer getUserRankInChallenge(@Param("challenge") ClubChallenge challenge, @Param("userProgress") Integer userProgress);
    
    // Count participations by status
    Long countByChallengeAndStatus(ClubChallenge challenge, ClubChallengeParticipation.ParticipationStatus status);
    
    // Count completed participations
    Long countByChallengeAndCompletedTrue(ClubChallenge challenge);
    
    // Count user's completed challenges
    Long countByUserAndCompletedTrue(User user);
    
    // Find participations that need progress update
    @Query("SELECT ccp FROM ClubChallengeParticipation ccp WHERE ccp.status = 'ACTIVE' AND ccp.lastActiveAt >= :sinceUpdate")
    List<ClubChallengeParticipation> findParticipationsNeedingUpdate(@Param("sinceUpdate") LocalDateTime sinceUpdate);
    
    // Find top performers (most completed challenges)
    @Query("SELECT ccp.user, COUNT(ccp) as completedCount FROM ClubChallengeParticipation ccp WHERE ccp.completed = true GROUP BY ccp.user ORDER BY completedCount DESC")
    List<Object[]> findTopChallengePerformers();
    
    // Find user's challenge statistics by type
    @Query("SELECT ccp.challenge.type, COUNT(ccp) as participationCount, SUM(CASE WHEN ccp.completed = true THEN 1 ELSE 0 END) as completedCount FROM ClubChallengeParticipation ccp WHERE ccp.user = :user GROUP BY ccp.challenge.type")
    List<Object[]> getUserChallengeStatsByType(@Param("user") User user);
    
    // Find users close to completing challenge
    @Query("SELECT ccp FROM ClubChallengeParticipation ccp WHERE ccp.challenge = :challenge AND ccp.status = 'ACTIVE' AND ccp.completed = false AND (ccp.currentProgress * 100.0 / ccp.challenge.targetValue) >= :minProgressPercentage ORDER BY ccp.currentProgress DESC")
    List<ClubChallengeParticipation> findUsersCloseToCompletion(@Param("challenge") ClubChallenge challenge, @Param("minProgressPercentage") Double minProgressPercentage);
    
    // Find inactive participants (for engagement)
    @Query("SELECT ccp FROM ClubChallengeParticipation ccp WHERE ccp.status = 'ACTIVE' AND ccp.completed = false AND ccp.lastActiveAt < :cutoffDate")
    List<ClubChallengeParticipation> findInactiveParticipants(@Param("cutoffDate") LocalDateTime cutoffDate);
}
