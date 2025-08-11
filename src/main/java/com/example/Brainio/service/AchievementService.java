package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Achievement;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserAchievement;
import com.example.Brainio.entity.UserProgress;
import com.example.Brainio.repository.AchievementRepository;
import com.example.Brainio.repository.SpeechResultRepository;
import com.example.Brainio.repository.UserAchievementRepository;
import com.example.Brainio.repository.UserProgressRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AchievementService {
    
    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserProgressRepository userProgressRepository;
    private final SpeechResultRepository speechResultRepository;
    
    // ========== ACHIEVEMENT MANAGEMENT ==========
    
    public List<Achievement> getAllActiveAchievements() {
        return achievementRepository.findByIsActiveTrueOrderByTypeAscRequirementAsc();
    }
    
    public List<Achievement> getAchievementsByType(Achievement.AchievementType type) {
        return achievementRepository.findByTypeAndIsActiveTrueOrderByRequirementAsc(type);
    }
    
    public List<UserAchievement> getUserAchievements(User user) {
        return userAchievementRepository.findByUserOrderByUnlockedAtDesc(user);
    }
    
    public List<UserAchievement> getUserDisplayedAchievements(User user) {
        return userAchievementRepository.findByUserAndIsDisplayedTrueOrderByUnlockedAtDesc(user);
    }
    
    public List<UserAchievement> getUnnotifiedAchievements(User user) {
        return userAchievementRepository.findByUserAndIsNotifiedFalseOrderByUnlockedAtDesc(user);
    }
    
    public boolean hasUserAchievement(User user, Achievement achievement) {
        return userAchievementRepository.existsByUserAndAchievement(user, achievement);
    }
    
    // ========== ACHIEVEMENT CHECKING & UNLOCKING ==========
    
    @Transactional
    public List<UserAchievement> checkAndUnlockAchievements(User user, AchievementTrigger trigger) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        switch (trigger) {
            case LESSON_COMPLETED -> newAchievements.addAll(checkLessonAchievements(user));
            case POINTS_EARNED -> newAchievements.addAll(checkPointsAchievements(user));
            case STREAK_UPDATED -> newAchievements.addAll(checkStreakAchievements(user));
            case EXERCISE_COMPLETED -> newAchievements.addAll(checkExerciseAchievements(user));
            case SPEECH_PRACTICE -> newAchievements.addAll(checkSpeechAchievements(user));
            case LOGIN -> newAchievements.addAll(checkTimeBasedAchievements(user));
            case PROFILE_UPDATE -> newAchievements.addAll(checkSocialAchievements(user));
            case FRIEND_ADDED -> newAchievements.addAll(checkSocialAchievements(user));
            case CHALLENGE_COMPLETED -> newAchievements.addAll(checkChallengeAchievements(user));
        }
        
        // Mark achievements as notified
        newAchievements.forEach(ua -> ua.setIsNotified(false)); // Will be notified by frontend
        
        return newAchievements;
    }
    
    @Transactional
    public UserAchievement unlockAchievement(User user, Achievement achievement, String customMessage) {
        // Check if user already has this achievement
        if (hasUserAchievement(user, achievement)) {
            log.info("User {} already has achievement {}", user.getUsername(), achievement.getName());
            return null;
        }
        
        UserAchievement userAchievement = UserAchievement.builder()
                .user(user)
                .achievement(achievement)
                .unlockMessage(customMessage != null ? customMessage : generateUnlockMessage(achievement))
                .isDisplayed(true)
                .isNotified(false)
                .build();
        
        UserAchievement saved = userAchievementRepository.save(userAchievement);
        
        // Award achievement points to user
        user.setTotalPoints(user.getTotalPoints() + achievement.getRewardPoints());
        
        log.info("Achievement unlocked: {} for user: {}", achievement.getName(), user.getUsername());
        return saved;
    }
    
    // ========== SPECIFIC ACHIEVEMENT CHECKERS ==========
    
    private List<UserAchievement> checkLessonAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        long completedLessons = userProgressRepository.countByUserAndCompletedTrue(user);
        
        // Check lesson milestone achievements
        List<Achievement> lessonAchievements = getAchievementsByType(Achievement.AchievementType.LESSONS_COMPLETED);
        for (Achievement achievement : lessonAchievements) {
            if (completedLessons >= achievement.getRequirement() && !hasUserAchievement(user, achievement)) {
                UserAchievement unlocked = unlockAchievement(user, achievement, 
                    String.format("Congratulations! You've completed %d lessons!", completedLessons));
                if (unlocked != null) newAchievements.add(unlocked);
            }
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkPointsAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        int totalPoints = user.getTotalPoints();
        
        List<Achievement> pointsAchievements = getAchievementsByType(Achievement.AchievementType.POINTS_MILESTONE);
        for (Achievement achievement : pointsAchievements) {
            if (totalPoints >= achievement.getRequirement() && !hasUserAchievement(user, achievement)) {
                UserAchievement unlocked = unlockAchievement(user, achievement,
                    String.format("Amazing! You've earned %d total points!", totalPoints));
                if (unlocked != null) newAchievements.add(unlocked);
            }
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkStreakAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        int maxStreak = user.getMaxStreak();
        
        List<Achievement> streakAchievements = getAchievementsByType(Achievement.AchievementType.STREAK_MILESTONE);
        for (Achievement achievement : streakAchievements) {
            if (maxStreak >= achievement.getRequirement() && !hasUserAchievement(user, achievement)) {
                UserAchievement unlocked = unlockAchievement(user, achievement,
                    String.format("Incredible streak! You've reached %d days!", maxStreak));
                if (unlocked != null) newAchievements.add(unlocked);
            }
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkExerciseAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        // Check if last lesson was completed with 100% accuracy
        List<UserProgress> recentProgress = userProgressRepository.findByUserOrderByUpdatedAtDesc(user);
        if (!recentProgress.isEmpty()) {
            UserProgress latest = recentProgress.get(0);
            if (latest.getAccuracyRate() != null && latest.getAccuracyRate() >= 100.0) {
                List<Achievement> perfectAchievements = getAchievementsByType(Achievement.AchievementType.PERFECT_LESSON);
                for (Achievement achievement : perfectAchievements) {
                    if (!hasUserAchievement(user, achievement)) {
                        UserAchievement unlocked = unlockAchievement(user, achievement,
                            "Perfect score! You got everything right!");
                        if (unlocked != null) newAchievements.add(unlocked);
                        break; // Only unlock one perfect lesson achievement
                    }
                }
            }
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkSpeechAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        long speechAttempts = speechResultRepository.countSpeechExercisesCompleted(user);
        Double avgPronunciation = speechResultRepository.getAveragePronunciationScore(user);
        
        // Check pronunciation master achievement
        if (avgPronunciation != null && avgPronunciation >= 90.0 && speechAttempts >= 10) {
            List<Achievement> pronunciationAchievements = getAchievementsByType(Achievement.AchievementType.PRONUNCIATION_MASTER);
            for (Achievement achievement : pronunciationAchievements) {
                if (!hasUserAchievement(user, achievement)) {
                    UserAchievement unlocked = unlockAchievement(user, achievement,
                        String.format("Pronunciation master! %.1f%% average score!", avgPronunciation));
                    if (unlocked != null) newAchievements.add(unlocked);
                    break;
                }
            }
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkTimeBasedAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        LocalTime now = LocalTime.now();
        
        // Early bird achievement (before 9 AM)
        if (now.isBefore(LocalTime.of(9, 0))) {
            List<Achievement> earlyBirdAchievements = getAchievementsByType(Achievement.AchievementType.EARLY_BIRD);
            for (Achievement achievement : earlyBirdAchievements) {
                if (!hasUserAchievement(user, achievement)) {
                    UserAchievement unlocked = unlockAchievement(user, achievement,
                        "Early bird! Learning before 9 AM shows dedication!");
                    if (unlocked != null) newAchievements.add(unlocked);
                    break;
                }
            }
        }
        
        // Night owl achievement (after 10 PM)
        if (now.isAfter(LocalTime.of(22, 0))) {
            List<Achievement> nightOwlAchievements = getAchievementsByType(Achievement.AchievementType.NIGHT_OWL);
            for (Achievement achievement : nightOwlAchievements) {
                if (!hasUserAchievement(user, achievement)) {
                    UserAchievement unlocked = unlockAchievement(user, achievement,
                        "Night owl! Studying late shows commitment!");
                    if (unlocked != null) newAchievements.add(unlocked);
                    break;
                }
            }
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkSocialAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        // For now, just check if profile is complete
        if (user.getFirstName() != null && user.getLastName() != null && 
            user.getEmail() != null && user.getAvatar() != null) {
            
            // Could add a "Profile Complete" achievement here
            log.info("User {} has a complete profile", user.getUsername());
        }
        
        return newAchievements;
    }
    
    private List<UserAchievement> checkChallengeAchievements(User user) {
        List<UserAchievement> newAchievements = new ArrayList<>();
        
        // Could check for challenge completion achievements here
        // For now, just placeholder
        log.info("Checking challenge achievements for user: {}", user.getUsername());
        
        return newAchievements;
    }
    
    // ========== HELPER METHODS ==========
    
    private String generateUnlockMessage(Achievement achievement) {
        return switch (achievement.getType()) {
            case STREAK_MILESTONE -> "You're on fire! Keep that streak going!";
            case POINTS_MILESTONE -> "Points master! Your dedication is paying off!";
            case LESSONS_COMPLETED -> "Learning champion! Another milestone reached!";
            case PERFECT_LESSON -> "Perfection! You nailed that lesson!";
            case EARLY_BIRD -> "Rise and shine! Early learning is the best learning!";
            case NIGHT_OWL -> "Burning the midnight oil! Dedication at its finest!";
            case PRONUNCIATION_MASTER -> "Your pronunciation is spot on! Native-level skills!";
            default -> "Achievement unlocked! Great job!";
        };
    }
    
    @Transactional
    public void markAchievementsAsNotified(List<Long> achievementIds) {
        for (Long id : achievementIds) {
            userAchievementRepository.findById(id).ifPresent(ua -> {
                ua.setIsNotified(true);
                userAchievementRepository.save(ua);
            });
        }
    }
    
    public AchievementStatistics getUserAchievementStatistics(User user) {
        long totalAchievements = userAchievementRepository.countByUser(user);
        Integer totalRewardPoints = userAchievementRepository.getTotalAchievementPoints(user);
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        List<UserAchievement> todaysAchievements = userAchievementRepository.findTodaysAchievements(user, startOfDay, endOfDay);
        
        return AchievementStatistics.builder()
                .totalAchievements(totalAchievements)
                .totalRewardPoints(totalRewardPoints != null ? totalRewardPoints : 0)
                .todaysAchievements(todaysAchievements.size())
                .latestAchievements(getUserAchievements(user).stream().limit(5).toList())
                .build();
    }
    
    // ========== ENUMS AND INNER CLASSES ==========
    
    public enum AchievementTrigger {
        LESSON_COMPLETED,
        EXERCISE_COMPLETED,
        POINTS_EARNED,
        STREAK_UPDATED,
        SPEECH_PRACTICE,
        LOGIN,
        PROFILE_UPDATE,
        FRIEND_ADDED,
        CHALLENGE_COMPLETED
    }
    
    @lombok.Builder
    @lombok.Data
    public static class AchievementStatistics {
        private long totalAchievements;
        private int totalRewardPoints;
        private int todaysAchievements;
        private List<UserAchievement> latestAchievements;
    }
}
