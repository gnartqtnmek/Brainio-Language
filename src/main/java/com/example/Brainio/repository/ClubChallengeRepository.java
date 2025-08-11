package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.ClubChallenge;
import com.example.Brainio.entity.User;

@Repository
public interface ClubChallengeRepository extends JpaRepository<ClubChallenge, Long> {
    
    // Find challenges for a specific club
    List<ClubChallenge> findByClubOrderByCreatedAtDesc(Club club);
    
    // Find active challenges for a club
    List<ClubChallenge> findByClubAndStatusOrderByEndDateAsc(Club club, ClubChallenge.ChallengeStatus status);
    
    // Find challenges by creator
    List<ClubChallenge> findByCreatorOrderByCreatedAtDesc(User creator);
    
    // Find challenges by type and club
    List<ClubChallenge> findByClubAndTypeOrderByStartDateDesc(Club club, ClubChallenge.ChallengeType type);
    
    // Find challenges ending soon (within hours)
    @Query("SELECT cc FROM ClubChallenge cc WHERE cc.status = 'ACTIVE' AND cc.endDate BETWEEN :now AND :deadline ORDER BY cc.endDate ASC")
    List<ClubChallenge> findChallengesEndingSoon(@Param("now") LocalDateTime now, @Param("deadline") LocalDateTime deadline);
    
    // Find challenges that have ended but not yet processed
    @Query("SELECT cc FROM ClubChallenge cc WHERE cc.status = 'ACTIVE' AND cc.endDate <= :now")
    List<ClubChallenge> findEndedChallenges(@Param("now") LocalDateTime now);
    
    // Find upcoming challenges (haven't started yet)
    @Query("SELECT cc FROM ClubChallenge cc WHERE cc.status = 'PENDING' AND cc.startDate > :now ORDER BY cc.startDate ASC")
    List<ClubChallenge> findUpcomingChallenges(@Param("now") LocalDateTime now);
    
    // Find challenges within date range
    List<ClubChallenge> findByClubAndStartDateBetweenOrderByStartDateDesc(Club club, LocalDateTime start, LocalDateTime end);
    
    // Count challenges by club and status
    Long countByClubAndStatus(Club club, ClubChallenge.ChallengeStatus status);
    
    // Count challenges by type
    Long countByType(ClubChallenge.ChallengeType type);
    
    // Find popular challenge types
    @Query("SELECT cc.type, COUNT(cc) as challengeCount FROM ClubChallenge cc GROUP BY cc.type ORDER BY challengeCount DESC")
    List<Object[]> findPopularChallengeTypes();
    
    // Find clubs with most challenges
    @Query("SELECT cc.club, COUNT(cc) as challengeCount FROM ClubChallenge cc GROUP BY cc.club ORDER BY challengeCount DESC")
    List<Object[]> findClubsWithMostChallenges();
    
    // Find challenges with high participation
    @Query("SELECT cc FROM ClubChallenge cc WHERE cc.participantCount >= :minParticipants ORDER BY cc.participantCount DESC")
    List<ClubChallenge> findHighParticipationChallenges(@Param("minParticipants") Integer minParticipants);
    
    // Find challenges with high completion rate
    @Query("SELECT cc FROM ClubChallenge cc WHERE cc.participantCount > 0 AND (cc.completionCount * 100.0 / cc.participantCount) >= :minCompletionRate ORDER BY (cc.completionCount * 100.0 / cc.participantCount) DESC")
    List<ClubChallenge> findHighCompletionRateChallenges(@Param("minCompletionRate") Double minCompletionRate);
}
