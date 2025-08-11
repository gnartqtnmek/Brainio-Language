package com.example.Brainio.service;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.Story;
import com.example.Brainio.entity.StoryProgress;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.StoryRepository;
import com.example.Brainio.repository.StoryProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StoryService {
    
    private final StoryRepository storyRepository;
    private final StoryProgressRepository storyProgressRepository;
    private final AchievementService achievementService;
    private final DailyChallengeService dailyChallengeService;
    
    // ========== STORY MANAGEMENT ==========
    
    public List<Story> getAllActiveStories() {
        return storyRepository.findByIsActiveTrueOrderByCreatedAtDesc();
    }
    
    public List<Story> getStoriesByLanguage(Language language) {
        return storyRepository.findByLanguageAndIsActiveTrueOrderByDifficultyAsc(language);
    }
    
    public List<Story> getStoriesByDifficulty(Integer difficulty) {
        return storyRepository.findByDifficultyAndIsActiveTrueOrderByCreatedAtDesc(difficulty);
    }
    
    public List<Story> getFeaturedStories() {
        return storyRepository.findByIsFeaturedTrueAndIsActiveTrueOrderByCreatedAtDesc();
    }
    
    public List<Story> getStoriesByType(Story.StoryType type) {
        return storyRepository.findByTypeAndIsActiveTrueOrderByDifficultyAsc(type);
    }
    
    public Optional<Story> getStoryById(Long id) {
        return storyRepository.findById(id);
    }
    
    public List<Story> searchStories(String searchTerm) {
        return storyRepository.searchStories(searchTerm);
    }
    
    public List<Story> getBeginnerStories() {
        return storyRepository.findBeginnerStories();
    }
    
    public List<Story> getAdvancedStories() {
        return storyRepository.findAdvancedStories();
    }
    
    public List<Story> getPopularStories() {
        return storyRepository.findPopularStories();
    }
    
    public List<Story> getRecentStories() {
        return storyRepository.findRecentStories();
    }
    
    public List<Story> getRandomStoriesForLanguage(Language language, int limit) {
        return storyRepository.findRandomStoriesForLanguage(language.getId(), limit);
    }
    
    // ========== STORY PROGRESS MANAGEMENT ==========
    
    public Optional<StoryProgress> getUserStoryProgress(User user, Story story) {
        return storyProgressRepository.findByUserAndStory(user, story);
    }
    
    public List<StoryProgress> getUserStoryProgress(User user) {
        return storyProgressRepository.findByUserOrderByLastReadAtDesc(user);
    }
    
    public List<StoryProgress> getUserCompletedStories(User user) {
        return storyProgressRepository.findByUserAndCompletedTrueOrderByCompletedAtDesc(user);
    }
    
    public List<StoryProgress> getUserInProgressStories(User user) {
        return storyProgressRepository.findByUserAndCompletedFalseOrderByLastReadAtDesc(user);
    }
    
    @Transactional
    public StoryProgress startStory(User user, Story story) {
        // Check if user already started this story
        Optional<StoryProgress> existing = getUserStoryProgress(user, story);
        if (existing.isPresent()) {
            StoryProgress progress = existing.get();
            progress.setLastReadAt(LocalDateTime.now());
            return storyProgressRepository.save(progress);
        }
        
        // Create new progress
        StoryProgress progress = StoryProgress.builder()
                .user(user)
                .story(story)
                .currentSlide(0)
                .completed(false)
                .score(0)
                .startedAt(LocalDateTime.now())
                .lastReadAt(LocalDateTime.now())
                .build();
        
        return storyProgressRepository.save(progress);
    }
    
    @Transactional
    public StoryProgress updateStoryProgress(User user, Story story, Integer slideNumber) {
        StoryProgress progress = getUserStoryProgress(user, story)
                .orElseGet(() -> startStory(user, story));
        
        progress.updateProgress(slideNumber);
        StoryProgress saved = storyProgressRepository.save(progress);
        
        // Check if story was just completed
        if (saved.getCompleted() && progress.getCompletedAt() == null) {
            handleStoryCompletion(user, saved);
        }
        
        return saved;
    }
    
    @Transactional
    public StoryProgress completeStory(User user, Story story, Integer finalScore, Integer correctAnswers, Integer totalQuestions) {
        StoryProgress progress = getUserStoryProgress(user, story)
                .orElseGet(() -> startStory(user, story));
        
        // Update final statistics
        progress.setScore(finalScore);
        progress.setCorrectAnswers(correctAnswers);
        progress.setTotalQuestions(totalQuestions);
        progress.completeStory();
        
        StoryProgress saved = storyProgressRepository.save(progress);
        handleStoryCompletion(user, saved);
        
        return saved;
    }
    
    @Transactional
    public void updateReadingTime(User user, Story story, Integer minutesSpent) {
        StoryProgress progress = getUserStoryProgress(user, story)
                .orElseGet(() -> startStory(user, story));
        
        progress.setTimeSpentMinutes(progress.getTimeSpentMinutes() + minutesSpent);
        progress.setLastReadAt(LocalDateTime.now());
        storyProgressRepository.save(progress);
    }
    
    private void handleStoryCompletion(User user, StoryProgress progress) {
        Story story = progress.getStory();
        
        // Award points based on story difficulty and performance
        int basePoints = story.getDifficulty() * 20; // 20-100 points based on difficulty
        int bonusPoints = 0;
        
        // Bonus for high comprehension
        if (progress.getTotalQuestions() > 0) {
            double accuracy = progress.getComprehensionAccuracy();
            if (accuracy >= 90) bonusPoints += 30;
            else if (accuracy >= 75) bonusPoints += 15;
        }
        
        // Bonus for fast reading
        if (progress.getTimeSpentMinutes() <= story.getEstimatedMinutes()) {
            bonusPoints += 10;
        }
        
        int totalPoints = basePoints + bonusPoints;
        user.setTotalPoints(user.getTotalPoints() + totalPoints);
        
        // Track story completion for daily challenges
        dailyChallengeService.trackStoryCompletion(user);
        
        // Check for story-related achievements
        achievementService.checkAndUnlockAchievements(user, AchievementService.AchievementTrigger.LESSON_COMPLETED);
        
        log.info("Story completed: {} by user: {}, awarded {} points", 
                story.getTitle(), user.getUsername(), totalPoints);
    }
    
    // ========== STORY STATISTICS ==========
    
    public StoryStatistics getUserStoryStatistics(User user) {
        long totalStories = storyProgressRepository.countByUser(user);
        long completedStories = storyProgressRepository.countByUserAndCompletedTrue(user);
        Integer totalReadingTime = storyProgressRepository.getTotalReadingTime(user);
        Double averageComprehension = storyProgressRepository.getAverageComprehensionScore(user);
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        List<StoryProgress> todaysStories = storyProgressRepository.findTodaysCompletedStories(user, startOfDay, endOfDay);
        Integer readingStreak = storyProgressRepository.getCurrentReadingStreak(user.getId());
        boolean readToday = storyProgressRepository.hasReadStoryToday(user, startOfDay, endOfDay);
        
        return StoryStatistics.builder()
                .totalStoriesStarted(totalStories)
                .completedStories(completedStories)
                .totalReadingTimeMinutes(totalReadingTime != null ? totalReadingTime : 0)
                .averageComprehensionScore(averageComprehension != null ? averageComprehension : 0.0)
                .storiesCompletedToday(todaysStories.size())
                .currentReadingStreak(readingStreak != null ? readingStreak : 0)
                .readStoryToday(readToday)
                .build();
    }
    
    public List<StoryProgress> getBestComprehensionScores(User user) {
        return storyProgressRepository.findBestComprehensionScores(user);
    }
    
    // ========== STORY CONTENT HELPER ==========
    
    public StoryContent parseStoryContent(String contentJson) {
        // In production, use proper JSON parsing (Jackson, Gson)
        // For now, return a simple structure
        return StoryContent.builder()
                .title("Sample Story")
                .slides(List.of(
                    new StorySlide(1, "Once upon a time...", "story1.jpg", null),
                    new StorySlide(2, "There lived a brave knight...", "story2.jpg", 
                        new StoryQuestion("What did the knight do?", 
                            List.of("Fought dragons", "Saved princess", "Both"), "Both"))
                ))
                .build();
    }
    
    // ========== STORY RECOMMENDATIONS ==========
    
    public List<Story> getRecommendedStories(User user, int limit) {
        // Get user's completed stories to understand preferences
        List<StoryProgress> completedStories = getUserCompletedStories(user);
        
        if (completedStories.isEmpty()) {
            // New user - recommend beginner stories
            return getBeginnerStories().stream().limit(limit).toList();
        }
        
        // Find most common difficulty level
        int avgDifficulty = (int) completedStories.stream()
                .mapToInt(sp -> sp.getStory().getDifficulty())
                .average()
                .orElse(1.0);
        
        // Recommend stories at similar or slightly higher difficulty
        return storyRepository.findByDifficultyAndIsActiveTrueOrderByCreatedAtDesc(
                Math.min(5, avgDifficulty + 1)).stream().limit(limit).toList();
    }
    
    // ========== INNER CLASSES ==========
    
    @lombok.Builder
    @lombok.Data
    public static class StoryStatistics {
        private long totalStoriesStarted;
        private long completedStories;
        private int totalReadingTimeMinutes;
        private double averageComprehensionScore;
        private int storiesCompletedToday;
        private int currentReadingStreak;
        private boolean readStoryToday;
    }
    
    @lombok.Builder
    @lombok.Data
    public static class StoryContent {
        private String title;
        private List<StorySlide> slides;
    }
    
    @lombok.AllArgsConstructor
    @lombok.Data
    public static class StorySlide {
        private int slideNumber;
        private String text;
        private String imageUrl;
        private StoryQuestion question; // Optional comprehension question
    }
    
    @lombok.AllArgsConstructor
    @lombok.Data
    public static class StoryQuestion {
        private String question;
        private List<String> options;
        private String correctAnswer;
    }
}
