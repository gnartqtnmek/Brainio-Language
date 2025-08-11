package com.example.Brainio.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.DailyChallenge;

@Repository
public interface DailyChallengeRepository extends JpaRepository<DailyChallenge, Long> {
    
    // Find challenges for specific date
    List<DailyChallenge> findByChallengeDateAndIsActiveTrueOrderByDifficultyAscRewardPointsDesc(LocalDate challengeDate);
    
    // Find today's challenges
    @Query("SELECT dc FROM DailyChallenge dc WHERE dc.challengeDate = CURRENT_DATE AND dc.isActive = true ORDER BY dc.difficulty ASC, dc.rewardPoints DESC")
    List<DailyChallenge> findTodaysChallenges();
    
    // Find challenges by type and date
    List<DailyChallenge> findByTypeAndChallengeDateAndIsActiveTrue(DailyChallenge.ChallengeType type, LocalDate challengeDate);
    
    // Find challenges by difficulty
    List<DailyChallenge> findByDifficultyAndIsActiveTrueOrderByChallengeDateDesc(String difficulty);
    
    // Find challenges within date range
    List<DailyChallenge> findByChallengeDateBetweenAndIsActiveTrueOrderByChallengeDateDesc(LocalDate startDate, LocalDate endDate);
    
    // Check if challenge exists for date and type
    boolean existsByChallengeDateAndTypeAndIsActiveTrue(LocalDate challengeDate, DailyChallenge.ChallengeType type);
    
    // Find upcoming challenges
    @Query("SELECT dc FROM DailyChallenge dc WHERE dc.challengeDate > CURRENT_DATE AND dc.isActive = true ORDER BY dc.challengeDate ASC")
    List<DailyChallenge> findUpcomingChallenges();
    
    // Find past challenges
    @Query("SELECT dc FROM DailyChallenge dc WHERE dc.challengeDate < CURRENT_DATE AND dc.isActive = true ORDER BY dc.challengeDate DESC")
    List<DailyChallenge> findPastChallenges();
    
    // Find challenge by date and type
    Optional<DailyChallenge> findByChallengeDateAndTypeAndIsActiveTrue(LocalDate challengeDate, DailyChallenge.ChallengeType type);
    
    // Count challenges by type
    long countByTypeAndIsActiveTrue(DailyChallenge.ChallengeType type);
    
    // Find challenges with high rewards
    @Query("SELECT dc FROM DailyChallenge dc WHERE dc.rewardPoints >= :minReward AND dc.isActive = true ORDER BY dc.rewardPoints DESC")
    List<DailyChallenge> findHighRewardChallenges(@Param("minReward") Integer minReward);
}
