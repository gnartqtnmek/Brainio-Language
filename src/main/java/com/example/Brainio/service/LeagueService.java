package com.example.Brainio.service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.League;
import com.example.Brainio.entity.LeagueParticipation;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.LeagueParticipationRepository;
import com.example.Brainio.repository.LeagueRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeagueService {
    
    private final LeagueRepository leagueRepository;
    private final LeagueParticipationRepository participationRepository;
    private final NotificationService notificationService;
    private final AchievementService achievementService;
    
    // ========== LEAGUE MANAGEMENT ==========
    
    @Transactional
    public void initializeLeagues() {
        // Create all league tiers if they don't exist
        for (League.LeagueTier tier : League.LeagueTier.values()) {
            if (!leagueRepository.existsByTierAndIsActiveTrue(tier)) {
                League league = League.builder()
                        .name(tier.getDisplayName())
                        .description("Compete with learners at your level in " + tier.getDisplayName())
                        .tier(tier)
                        .iconUrl("/images/leagues/" + tier.name().toLowerCase() + ".png")
                        .colorCode(tier.getColorCode())
                        .minPoints(tier.getMinPoints())
                        .maxMembers(50) // Standard league size
                        .build();
                
                leagueRepository.save(league);
                log.info("Created league: {}", tier.getDisplayName());
            }
        }
    }
    
    @Transactional
    public LeagueParticipation joinUserToLeague(User user) {
        // Check if user is already in an active league
        Optional<LeagueParticipation> currentParticipation = participationRepository.findCurrentParticipation(user);
        if (currentParticipation.isPresent() && currentParticipation.get().isActive()) {
            return currentParticipation.get(); // Already in a league
        }
        
        // Find appropriate league based on user's total points
        League suitableLeague = findSuitableLeague(user);
        
        // Get current week boundaries
        LocalDateTime weekStart = getWeekStart();
        LocalDateTime weekEnd = getWeekEnd();
        
        // Check if league has space
        Long currentParticipants = participationRepository.countCurrentParticipants(suitableLeague, LocalDateTime.now());
        if (currentParticipants >= suitableLeague.getMaxMembers()) {
            // Try to find a less crowded league at the same tier
            // For now, just allow overflow - in production, create multiple instances
            log.warn("League {} is full ({}/{}), but allowing user {} to join", 
                    suitableLeague.getTier(), currentParticipants, suitableLeague.getMaxMembers(), user.getUsername());
        }
        
        LeagueParticipation participation = LeagueParticipation.builder()
                .league(suitableLeague)
                .user(user)
                .weekStart(weekStart)
                .weekEnd(weekEnd)
                .status(LeagueParticipation.ParticipationStatus.ACTIVE)
                .build();
        
        LeagueParticipation saved = participationRepository.save(participation);
        
        log.info("User {} joined {} league for week {}", 
                user.getUsername(), suitableLeague.getTier(), weekStart);
        
        return saved;
    }
    
    private League findSuitableLeague(User user) {
        // Find the highest league the user qualifies for
        Optional<League> league = leagueRepository.findHighestQualifyingLeague(user.getTotalPoints());
        
        if (league.isPresent()) {
            return league.get();
        }
        
        // Fallback to Bronze league
        return leagueRepository.findByTierAndIsActiveTrue(League.LeagueTier.BRONZE)
                .orElseThrow(() -> new RuntimeException("Bronze league not found - run initializeLeagues()"));
    }
    
    @Transactional
    public void addUserPoints(User user, Integer points) {
        Optional<LeagueParticipation> participation = participationRepository.findCurrentParticipation(user);
        
        if (participation.isEmpty()) {
            // Auto-join user to appropriate league
            participation = Optional.of(joinUserToLeague(user));
        }
        
        LeagueParticipation p = participation.get();
        if (p.isActive() && !p.isWeekCompleted()) {
            p.addPoints(points);
            participationRepository.save(p);
            
            log.debug("Added {} points to user {} in {} league", 
                    points, user.getUsername(), p.getLeague().getTier());
        }
    }
    
    // ========== WEEK MANAGEMENT ==========
    
    @Transactional
    public void processWeekEnd() {
        LocalDateTime now = LocalDateTime.now();
        List<LeagueParticipation> completedWeeks = participationRepository.findCompletedWeeks(now);
        
        log.info("Processing {} completed league weeks", completedWeeks.size());
        
        // Group by league and process promotions/relegations
        completedWeeks.stream()
                .collect(java.util.stream.Collectors.groupingBy(LeagueParticipation::getLeague))
                .forEach(this::processLeagueWeekEnd);
    }
    
    private void processLeagueWeekEnd(League league, List<LeagueParticipation> participants) {
        // Sort participants by points (descending)
        participants.sort((a, b) -> Integer.compare(b.getWeeklyPoints(), a.getWeeklyPoints()));
        
        // Update ranks
        for (int i = 0; i < participants.size(); i++) {
            participants.get(i).updateRank(i + 1);
        }
        
        // Process promotions (top N)
        int promotionCount = Math.min(league.getPromotionCount(), participants.size());
        for (int i = 0; i < promotionCount; i++) {
            LeagueParticipation p = participants.get(i);
            if (league.canPromote()) {
                promoteUser(p);
            } else {
                // Diamond league winners
                p.complete(LeagueParticipation.WeeklyResult.DIAMOND_WINNER);
                notificationService.sendLeaguePromotionNotification(p.getUser(), league); // Special diamond winner notification
                achievementService.checkAndUnlockAchievements(p.getUser(), AchievementService.AchievementTrigger.CHALLENGE_COMPLETED);
            }
        }
        
        // Process relegations (bottom N)
        int relegationCount = Math.min(league.getRelegationCount(), participants.size() - promotionCount);
        int startRelegation = participants.size() - relegationCount;
        for (int i = startRelegation; i < participants.size(); i++) {
            LeagueParticipation p = participants.get(i);
            if (league.canRelegate()) {
                relegateUser(p);
            } else {
                // Bronze league - just stay
                p.complete(LeagueParticipation.WeeklyResult.STAYED);
            }
        }
        
        // Mark remaining participants as stayed
        for (int i = promotionCount; i < startRelegation; i++) {
            LeagueParticipation p = participants.get(i);
            p.complete(LeagueParticipation.WeeklyResult.STAYED);
        }
        
        participationRepository.saveAll(participants);
        
        log.info("Processed {} league: {} promoted, {} relegated, {} stayed", 
                league.getTier(), promotionCount, relegationCount, startRelegation - promotionCount);
    }
    
    private void promoteUser(LeagueParticipation participation) {
        League currentLeague = participation.getLeague();
        League.LeagueTier nextTier = currentLeague.getTier().getNextTier();
        
        Optional<League> nextLeague = leagueRepository.findByTierAndIsActiveTrue(nextTier);
        if (nextLeague.isPresent()) {
            participation.promote();
            
            // Auto-join to next league for next week
            createNextWeekParticipation(participation.getUser(), nextLeague.get());
            
            // Notify user
            notificationService.sendLeaguePromotionNotification(participation.getUser(), nextLeague.get());
            
            // Check achievements
            achievementService.checkAndUnlockAchievements(participation.getUser(), AchievementService.AchievementTrigger.CHALLENGE_COMPLETED);
            
            log.info("User {} promoted from {} to {}", 
                    participation.getUser().getUsername(), currentLeague.getTier(), nextTier);
        }
    }
    
    private void relegateUser(LeagueParticipation participation) {
        League currentLeague = participation.getLeague();
        League.LeagueTier prevTier = currentLeague.getTier().getPreviousTier();
        
        Optional<League> prevLeague = leagueRepository.findByTierAndIsActiveTrue(prevTier);
        if (prevLeague.isPresent()) {
            participation.relegate();
            
            // Auto-join to previous league for next week
            createNextWeekParticipation(participation.getUser(), prevLeague.get());
            
            // Notify user
            notificationService.sendLeagueRelegationNotification(participation.getUser(), prevLeague.get());
            
            log.info("User {} relegated from {} to {}", 
                    participation.getUser().getUsername(), currentLeague.getTier(), prevTier);
        }
    }
    
    private void createNextWeekParticipation(User user, League league) {
        LocalDateTime nextWeekStart = getWeekStart().plusWeeks(1);
        LocalDateTime nextWeekEnd = getWeekEnd().plusWeeks(1);
        
        LeagueParticipation nextWeek = LeagueParticipation.builder()
                .league(league)
                .user(user)
                .weekStart(nextWeekStart)
                .weekEnd(nextWeekEnd)
                .status(LeagueParticipation.ParticipationStatus.ACTIVE)
                .build();
        
        participationRepository.save(nextWeek);
    }
    
    // ========== QUERIES ==========
    
    public List<League> getAllLeagues() {
        return leagueRepository.findByIsActiveTrueOrderByTierAsc();
    }
    
    public Optional<LeagueParticipation> getUserCurrentLeague(User user) {
        return participationRepository.findCurrentParticipation(user);
    }
    
    public List<LeagueParticipation> getLeagueLeaderboard(League league) {
        LocalDateTime now = LocalDateTime.now();
        return participationRepository.findCurrentWeekParticipants(league, now);
    }
    
    public List<LeagueParticipation> getUserLeagueHistory(User user) {
        return participationRepository.findByUserOrderByWeekStartDesc(user);
    }
    
    public Integer getUserRankInCurrentLeague(User user) {
        Optional<LeagueParticipation> participation = getUserCurrentLeague(user);
        if (participation.isEmpty()) return null;
        
        LeagueParticipation p = participation.get();
        return participationRepository.getUserRankInLeague(p.getLeague(), p.getWeeklyPoints(), LocalDateTime.now());
    }
    
    public List<LeagueParticipation> getUsersNearRank(User user, int range) {
        Optional<LeagueParticipation> participation = getUserCurrentLeague(user);
        if (participation.isEmpty()) return List.of();
        
        LeagueParticipation p = participation.get();
        Integer userRank = getUserRankInCurrentLeague(user);
        if (userRank == null) return List.of();
        
        int minRank = Math.max(1, userRank - range);
        int maxRank = userRank + range;
        
        return participationRepository.findUsersNearRank(p.getLeague(), minRank, maxRank, LocalDateTime.now());
    }
    
    // ========== NOTIFICATIONS ==========
    
    public void sendWeekEndingNotifications() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekEnd = getWeekEnd();
        long hoursRemaining = java.time.Duration.between(now, weekEnd).toHours();
        
        if (hoursRemaining <= 24 && hoursRemaining > 0) {
            List<LeagueParticipation> activeParticipations = participationRepository.findCompletedWeeks(weekEnd.minusMinutes(1));
            
            for (LeagueParticipation p : activeParticipations) {
                notificationService.sendLeagueWeekEndNotification(p.getUser(), p.getLeague(), hoursRemaining);
            }
            
            log.info("Sent week ending notifications to {} users", activeParticipations.size());
        }
    }
    
    // ========== HELPER METHODS ==========
    
    private LocalDateTime getWeekStart() {
        // Leagues start on Monday
        return LocalDateTime.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
    }
    
    private LocalDateTime getWeekEnd() {
        // Leagues end on Sunday at 23:59:59
        return getWeekStart().plusWeeks(1).minusSeconds(1);
    }
    
    // ========== STATISTICS ==========
    
    public LeagueStatistics getLeagueStatistics(User user) {
        List<LeagueParticipation> history = getUserLeagueHistory(user);
        Optional<LeagueParticipation> current = getUserCurrentLeague(user);
        
        Long totalParticipations = (long) history.size();
        Long promotions = participationRepository.countByUserAndResult(user, LeagueParticipation.WeeklyResult.PROMOTED);
        Long relegations = participationRepository.countByUserAndResult(user, LeagueParticipation.WeeklyResult.RELEGATED);
        Double avgWeeklyPoints = participationRepository.getUserAverageWeeklyPoints(user);
        
        League.LeagueTier currentTier = current.map(p -> p.getLeague().getTier()).orElse(null);
        Integer currentRank = current.isPresent() ? getUserRankInCurrentLeague(user) : null;
        Integer currentWeeklyPoints = current.map(LeagueParticipation::getWeeklyPoints).orElse(0);
        
        return LeagueStatistics.builder()
                .currentTier(currentTier)
                .currentRank(currentRank)
                .currentWeeklyPoints(currentWeeklyPoints)
                .totalParticipations(totalParticipations)
                .totalPromotions(promotions)
                .totalRelegations(relegations)
                .averageWeeklyPoints(avgWeeklyPoints != null ? avgWeeklyPoints : 0.0)
                .hoursUntilWeekEnd(current.isPresent() ? current.get().getHoursRemaining() : 0)
                .build();
    }
    
    @lombok.Builder
    @lombok.Data
    public static class LeagueStatistics {
        private League.LeagueTier currentTier;
        private Integer currentRank;
        private Integer currentWeeklyPoints;
        private Long totalParticipations;
        private Long totalPromotions;
        private Long totalRelegations;
        private Double averageWeeklyPoints;
        private Long hoursUntilWeekEnd;
    }
}
