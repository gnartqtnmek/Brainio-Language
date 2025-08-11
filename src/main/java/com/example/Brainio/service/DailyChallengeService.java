package com.example.Brainio.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.DailyChallenge;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserDailyChallenge;
import com.example.Brainio.repository.DailyChallengeRepository;
import com.example.Brainio.repository.UserDailyChallengeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DailyChallengeService {
    
    private final DailyChallengeRepository dailyChallengeRepository;
    private final UserDailyChallengeRepository userDailyChallengeRepository;
    private final AchievementService achievementService;
    
    private final Random random = new Random();
    
    // ========== DAILY CHALLENGE MANAGEMENT ==========
    
    public List<DailyChallenge> getTodaysChallenges() {
        return dailyChallengeRepository.findTodaysChallenges();
    }
    
    public List<DailyChallenge> getChallengesForDate(LocalDate date) {
        return dailyChallengeRepository.findByChallengeDateAndIsActiveTrueOrderByDifficultyAscRewardPointsDesc(date);
    }
    
    public List<UserDailyChallenge> getUserTodaysChallenges(User user) {
        return userDailyChallengeRepository.findTodaysChallengesForUser(user);
    }
    
    public List<UserDailyChallenge> getUserChallengesForDate(User user, LocalDate date) {
        return userDailyChallengeRepository.findUserChallengesForDate(user, date);
    }
    
    public Optional<UserDailyChallenge> getUserChallengeProgress(User user, DailyChallenge challenge) {
        return userDailyChallengeRepository.findByUserAndChallenge(user, challenge);
    }
    
    // ========== CHALLENGE GENERATION ==========
    
    @Transactional
    public List<DailyChallenge> generateDailyChallenges(LocalDate date) {
        List<DailyChallenge> challenges = new ArrayList<>();
        
        // Check if challenges already exist for this date
        List<DailyChallenge> existing = getChallengesForDate(date);
        if (!existing.isEmpty()) {
            log.info("Challenges already exist for date: {}", date);
            return existing;
        }
        
        // Generate 3-5 challenges for the day
        int challengeCount = 3 + random.nextInt(3); // 3-5 challenges
        
        for (int i = 0; i < challengeCount; i++) {
            DailyChallenge challenge = generateRandomChallenge(date);
            if (challenge != null) {
                challenges.add(dailyChallengeRepository.save(challenge));
            }
        }
        
        log.info("Generated {} challenges for date: {}", challenges.size(), date);
        return challenges;
    }
    
    private DailyChallenge generateRandomChallenge(LocalDate date) {
        DailyChallenge.ChallengeType[] types = DailyChallenge.ChallengeType.values();
        DailyChallenge.ChallengeType randomType = types[random.nextInt(types.length)];
        
        // Check if this type already exists for the date
        if (dailyChallengeRepository.existsByChallengeDateAndTypeAndIsActiveTrue(date, randomType)) {
            return null; // Skip duplicate types
        }
        
        ChallengeTemplate template = getChallengeTemplate(randomType);
        
        return DailyChallenge.builder()
                .challengeDate(date)
                .type(randomType)
                .title(template.getTitle())
                .description(template.getDescription())
                .targetValue(template.getTargetValue())
                .rewardPoints(template.getRewardPoints())
                .difficulty(template.getDifficulty())
                .isActive(true)
                .build();
    }
    
    private ChallengeTemplate getChallengeTemplate(DailyChallenge.ChallengeType type) {
        return switch (type) {
            case COMPLETE_LESSONS -> ChallengeTemplate.builder()
                    .title("Lesson Master")
                    .description("Complete 3 lessons today")
                    .targetValue(3)
                    .rewardPoints(75)
                    .difficulty("medium")
                    .build();
                    
            case EARN_POINTS -> ChallengeTemplate.builder()
                    .title("Point Collector")
                    .description("Earn 100 points today")
                    .targetValue(100)
                    .rewardPoints(50)
                    .difficulty("easy")
                    .build();
                    
            case PERFECT_EXERCISES -> ChallengeTemplate.builder()
                    .title("Perfectionist")
                    .description("Get 5 exercises perfect")
                    .targetValue(5)
                    .rewardPoints(100)
                    .difficulty("hard")
                    .build();
                    
            case STUDY_MINUTES -> ChallengeTemplate.builder()
                    .title("Time Scholar")
                    .description("Study for 30 minutes")
                    .targetValue(30)
                    .rewardPoints(60)
                    .difficulty("medium")
                    .build();
                    
            case MAINTAIN_STREAK -> ChallengeTemplate.builder()
                    .title("Streak Keeper")
                    .description("Maintain your learning streak")
                    .targetValue(1)
                    .rewardPoints(40)
                    .difficulty("easy")
                    .build();
                    
            case LISTENING_PRACTICE -> ChallengeTemplate.builder()
                    .title("Audio Expert")
                    .description("Complete 3 listening exercises")
                    .targetValue(3)
                    .rewardPoints(80)
                    .difficulty("medium")
                    .build();
                    
            case SPEAKING_PRACTICE -> ChallengeTemplate.builder()
                    .title("Voice Champion")
                    .description("Complete 2 speaking exercises")
                    .targetValue(2)
                    .rewardPoints(90)
                    .difficulty("hard")
                    .build();
                    
            case STORY_READING -> ChallengeTemplate.builder()
                    .title("Story Enthusiast")
                    .description("Read 1 complete story")
                    .targetValue(1)
                    .rewardPoints(70)
                    .difficulty("medium")
                    .build();
                    
            case ACCURACY_CHALLENGE -> ChallengeTemplate.builder()
                    .title("Precision Master")
                    .description("Maintain 90% accuracy")
                    .targetValue(90)
                    .rewardPoints(120)
                    .difficulty("hard")
                    .build();
                    
            case SPEED_CHALLENGE -> ChallengeTemplate.builder()
                    .title("Speed Learner")
                    .description("Complete lesson in 10 minutes")
                    .targetValue(10)
                    .rewardPoints(85)
                    .difficulty("hard")
                    .build();
                    
            case VOCABULARY_BOOST -> ChallengeTemplate.builder()
                    .title("Word Wizard")
                    .description("Learn 10 new words")
                    .targetValue(10)
                    .rewardPoints(65)
                    .difficulty("medium")
                    .build();
                    
            case PRONUNCIATION_PRACTICE -> ChallengeTemplate.builder()
                    .title("Pronunciation Pro")
                    .description("Practice pronunciation 5 times")
                    .targetValue(5)
                    .rewardPoints(95)
                    .difficulty("hard")
                    .build();
        };
    }
    
    // ========== CHALLENGE PARTICIPATION ==========
    
    @Transactional
    public UserDailyChallenge startChallenge(User user, DailyChallenge challenge) {
        // Check if user already started this challenge
        Optional<UserDailyChallenge> existing = getUserChallengeProgress(user, challenge);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        UserDailyChallenge userChallenge = UserDailyChallenge.builder()
                .user(user)
                .challenge(challenge)
                .currentProgress(0)
                .completed(false)
                .build();
        
        return userDailyChallengeRepository.save(userChallenge);
    }
    
    @Transactional
    public UserDailyChallenge updateChallengeProgress(User user, DailyChallenge challenge, Integer progressIncrement) {
        UserDailyChallenge userChallenge = getUserChallengeProgress(user, challenge)
                .orElseGet(() -> startChallenge(user, challenge));
        
        int newProgress = userChallenge.getCurrentProgress() + progressIncrement;
        userChallenge.updateProgress(newProgress);
        
        UserDailyChallenge saved = userDailyChallengeRepository.save(userChallenge);
        
        // Check if challenge is completed
        if (saved.getCompleted() && !saved.getCompleted()) { // Just completed
            handleChallengeCompletion(user, saved);
        }
        
        return saved;
    }
    
    @Transactional
    public void handleChallengeCompletion(User user, UserDailyChallenge userChallenge) {
        DailyChallenge challenge = userChallenge.getChallenge();
        
        // Award points to user
        user.setTotalPoints(user.getTotalPoints() + challenge.getRewardPoints());
        
        // Check for challenge-related achievements
        achievementService.checkAndUnlockAchievements(user, AchievementService.AchievementTrigger.CHALLENGE_COMPLETED);
        
        log.info("Challenge completed: {} by user: {}, awarded {} points", 
                challenge.getTitle(), user.getUsername(), challenge.getRewardPoints());
    }
    
    // ========== CHALLENGE PROGRESS TRACKING ==========
    
    @Transactional
    public void trackLessonCompletion(User user) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.COMPLETE_LESSONS, 1);
    }
    
    @Transactional
    public void trackPointsEarned(User user, Integer points) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.EARN_POINTS, points);
    }
    
    @Transactional
    public void trackPerfectExercise(User user) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.PERFECT_EXERCISES, 1);
    }
    
    @Transactional
    public void trackStudyTime(User user, Integer minutes) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.STUDY_MINUTES, minutes);
    }
    
    @Transactional
    public void trackListeningExercise(User user) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.LISTENING_PRACTICE, 1);
    }
    
    @Transactional
    public void trackSpeakingExercise(User user) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.SPEAKING_PRACTICE, 1);
        updateChallengesForType(user, DailyChallenge.ChallengeType.PRONUNCIATION_PRACTICE, 1);
    }
    
    @Transactional
    public void trackStoryCompletion(User user) {
        updateChallengesForType(user, DailyChallenge.ChallengeType.STORY_READING, 1);
    }
    
    private void updateChallengesForType(User user, DailyChallenge.ChallengeType type, Integer increment) {
        List<DailyChallenge> todaysChallenges = getTodaysChallenges();
        
        for (DailyChallenge challenge : todaysChallenges) {
            if (challenge.getType() == type) {
                updateChallengeProgress(user, challenge, increment);
            }
        }
    }
    
    // ========== STATISTICS ==========
    
    public ChallengeStatistics getUserChallengeStatistics(User user) {
        long totalCompleted = userDailyChallengeRepository.countByUserAndCompletedTrue(user);
        long todaysCompleted = userDailyChallengeRepository.countTodaysCompletedChallenges(user);
        Integer totalRewardPoints = userDailyChallengeRepository.getTotalChallengePoints(user);
        Integer currentStreak = userDailyChallengeRepository.getCurrentChallengeStreak(user.getId());
        boolean completedToday = userDailyChallengeRepository.hasCompletedChallengeToday(user);
        
        return ChallengeStatistics.builder()
                .totalCompletedChallenges(totalCompleted)
                .todaysCompletedChallenges(todaysCompleted)
                .totalRewardPoints(totalRewardPoints != null ? totalRewardPoints : 0)
                .currentStreak(currentStreak != null ? currentStreak : 0)
                .completedChallengeToday(completedToday)
                .build();
    }
    
    // ========== AUTO-GENERATION ==========
    
    @Transactional
    public void generateTomorrowsChallenges() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        generateDailyChallenges(tomorrow);
    }
    
    // ========== INNER CLASSES ==========
    
    @lombok.Builder
    @lombok.Data
    private static class ChallengeTemplate {
        private String title;
        private String description;
        private Integer targetValue;
        private Integer rewardPoints;
        private String difficulty;
    }
    
    @lombok.Builder
    @lombok.Data
    public static class ChallengeStatistics {
        private long totalCompletedChallenges;
        private long todaysCompletedChallenges;
        private int totalRewardPoints;
        private int currentStreak;
        private boolean completedChallengeToday;
    }
}
