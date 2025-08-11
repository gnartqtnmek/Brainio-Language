package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.PlacementTest;
import com.example.Brainio.entity.PlacementTest.TestType;
import com.example.Brainio.entity.PlacementTestResult;
import com.example.Brainio.entity.PlacementTestResult.ProficiencyRating;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.PlacementTestRepository;
import com.example.Brainio.repository.PlacementTestResultRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlacementTestService {
    
    private final PlacementTestRepository placementTestRepository;
    private final PlacementTestResultRepository resultRepository;
    private final AdaptiveLearningService adaptiveLearningService;
    
    // ========== TEST MANAGEMENT ==========
    
    public List<PlacementTest> getAvailableTests(Language language) {
        return placementTestRepository.findByLanguageAndIsActiveTrueOrderByDifficultyLevel(language);
    }
    
    public List<PlacementTest> getQuickTests(Language language) {
        return placementTestRepository.findQuickTests(language);
    }
    
    public List<PlacementTest> getComprehensiveTests(Language language) {
        return placementTestRepository.findComprehensiveTests(language);
    }
    
    public Optional<PlacementTest> getRecommendedTest(Language language, User user) {
        // Check user's previous results to suggest appropriate difficulty
        Optional<PlacementTestResult> latestResult = resultRepository
            .findLatestCompletedResult(user, language);
        
        Integer maxLevel = 3; // Default intermediate level
        if (latestResult.isPresent()) {
            PlacementTestResult result = latestResult.get();
            maxLevel = switch (result.getRating()) {
                case ABSOLUTE_BEGINNER, BEGINNER -> 2;
                case ELEMENTARY -> 3;
                case INTERMEDIATE -> 4;
                case UPPER_INTERMEDIATE, ADVANCED, PROFICIENT -> 5;
            };
        }
        
        return placementTestRepository.findRecommendedTest(language, maxLevel);
    }
    
    public List<TestType> getAvailableTestTypes(Language language) {
        return placementTestRepository.findAvailableTestTypes(language);
    }
    
    // ========== TEST TAKING ==========
    
    @Transactional
    public PlacementTestResult startTest(User user, PlacementTest test) {
        // Check if user took this test recently (within 24 hours)
        if (resultRepository.hasUserTakenTestRecently(user, test, LocalDateTime.now().minusHours(24))) {
            log.warn("User {} attempted to retake test {} too soon", user.getUsername(), test.getId());
            throw new IllegalStateException("You can only take this test once per day");
        }
        
        PlacementTestResult result = PlacementTestResult.builder()
            .user(user)
            .placementTest(test)
            .totalQuestions(test.getTotalQuestions())
            .build();
            
        return resultRepository.save(result);
    }
    
    @Transactional
    public PlacementTestResult submitAnswer(Long resultId, boolean correct, String detailData) {
        PlacementTestResult result = resultRepository.findById(resultId)
            .orElseThrow(() -> new IllegalArgumentException("Test result not found"));
        
        if (result.getIsCompleted()) {
            throw new IllegalStateException("Test already completed");
        }
        
        // Update answer counts
        if (correct) {
            result.setCorrectAnswers(result.getCorrectAnswers() + 1);
        }
        
        // Store detailed result (append to existing)
        String currentDetails = result.getDetailedResults() != null ? result.getDetailedResults() : "[]";
        // In real implementation, would properly parse and append JSON
        
        return resultRepository.save(result);
    }
    
    @Transactional
    public PlacementTestResult completeTest(Long resultId, int timeSpentMinutes) {
        PlacementTestResult result = resultRepository.findById(resultId)
            .orElseThrow(() -> new IllegalArgumentException("Test result not found"));
        
        if (result.getIsCompleted()) {
            throw new IllegalStateException("Test already completed");
        }
        
        // Calculate final score
        double accuracy = (double) result.getCorrectAnswers() / result.getTotalQuestions();
        double scoreBase = accuracy * 100.0;
        
        // Adjust score based on test difficulty and type
        double difficultyMultiplier = result.getPlacementTest().getDifficultyLevel() * 0.1 + 0.9;
        double finalScore = Math.min(100.0, scoreBase * difficultyMultiplier);
        
        result.setOverallScore(finalScore);
        result.setTimeSpentMinutes(timeSpentMinutes);
        result.completeTest(); // Sets completion flags and rating
        
        // Generate personalized recommendations
        generateRecommendations(result);
        
        // Create or update learning path based on results
        createLearningPathFromResult(result);
        
        PlacementTestResult savedResult = resultRepository.save(result);
        
        log.info("Completed placement test for user {}: Score {}, Rating {}", 
                result.getUser().getUsername(), finalScore, result.getRating());
        
        return savedResult;
    }
    
    // ========== RESULTS ANALYSIS ==========
    
    public List<PlacementTestResult> getUserResults(User user) {
        return resultRepository.findByUserOrderByTakenAtDesc(user);
    }
    
    public List<PlacementTestResult> getUserResultsForLanguage(User user, Language language) {
        return resultRepository.findByUserAndLanguageOrderByTakenAtDesc(user, language);
    }
    
    public Optional<PlacementTestResult> getLatestResult(User user, Language language) {
        return resultRepository.findLatestCompletedResult(user, language);
    }
    
    public Optional<PlacementTestResult> getBestResult(User user, Language language) {
        return resultRepository.findBestResult(user, language);
    }
    
    public Map<String, Object> getUserProficiencyProfile(User user, Language language) {
        Map<String, Object> profile = new HashMap<>();
        
        Optional<PlacementTestResult> latestResult = getLatestResult(user, language);
        Optional<PlacementTestResult> bestResult = getBestResult(user, language);
        
        if (latestResult.isPresent()) {
            PlacementTestResult result = latestResult.get();
            profile.put("currentLevel", result.getRating().getDisplayName());
            profile.put("currentScore", result.getOverallScore());
            profile.put("proficiencyLevel", result.getProficiencyLevel());
            profile.put("lastTested", result.getCompletedAt());
            profile.put("strengths", result.getStrengths());
            profile.put("weaknesses", result.getWeaknesses());
            profile.put("nextSteps", result.getNextSteps());
        }
        
        if (bestResult.isPresent() && !bestResult.equals(latestResult)) {
            PlacementTestResult result = bestResult.get();
            profile.put("bestScore", result.getOverallScore());
            profile.put("bestLevel", result.getRating().getDisplayName());
        }
        
        // Check if user needs retesting
        boolean needsRetest = latestResult.map(PlacementTestResult::needsRetake).orElse(true);
        profile.put("needsRetesting", needsRetest);
        
        return profile;
    }
    
    // ========== STATISTICS ==========
    
    public Map<String, Object> getTestStatistics(PlacementTest test) {
        Map<String, Object> stats = new HashMap<>();
        
        List<PlacementTestResult> results = resultRepository
            .findByPlacementTestAndIsCompletedTrueOrderByOverallScoreDesc(test);
        
        if (!results.isEmpty()) {
            Double averageScore = resultRepository.getAverageScoreForTest(test);
            Double completionRate = resultRepository.getCompletionRateForTest(test);
            
            stats.put("totalAttempts", results.size());
            stats.put("averageScore", averageScore != null ? averageScore : 0.0);
            stats.put("completionRate", completionRate != null ? completionRate : 0.0);
            stats.put("highestScore", results.get(0).getOverallScore());
            stats.put("lowestScore", results.get(results.size() - 1).getOverallScore());
            
            // Rating distribution
            List<Object[]> ratingCounts = resultRepository.countResultsByRating(test);
            Map<String, Long> ratingDistribution = new HashMap<>();
            for (Object[] count : ratingCounts) {
                ProficiencyRating rating = (ProficiencyRating) count[0];
                Long countValue = (Long) count[1];
                ratingDistribution.put(rating.getDisplayName(), countValue);
            }
            stats.put("ratingDistribution", ratingDistribution);
        }
        
        return stats;
    }
    
    public List<Object[]> getLanguageStatistics() {
        return resultRepository.getAverageScoresByLanguage();
    }
    
    // ========== ADAPTIVE RECOMMENDATIONS ==========
    
    public List<String> getPersonalizedRecommendations(User user, Language language) {
        List<String> recommendations = new ArrayList<>();
        
        Optional<PlacementTestResult> latestResult = getLatestResult(user, language);
        if (latestResult.isEmpty()) {
            recommendations.add("Take a placement test to assess your current level");
            return recommendations;
        }
        
        PlacementTestResult result = latestResult.get();
        ProficiencyRating rating = result.getRating();
        
        // Generate recommendations based on proficiency level
        switch (rating) {
            case ABSOLUTE_BEGINNER, BEGINNER -> {
                recommendations.add("Start with basic vocabulary and pronunciation");
                recommendations.add("Practice simple greetings and everyday phrases");
                recommendations.add("Use visual learning aids and audio pronunciation guides");
            }
            case ELEMENTARY -> {
                recommendations.add("Build your vocabulary with themed word groups");
                recommendations.add("Practice basic grammar structures");
                recommendations.add("Engage with simple stories and dialogues");
            }
            case INTERMEDIATE -> {
                recommendations.add("Focus on complex grammar patterns");
                recommendations.add("Practice reading longer texts");
                recommendations.add("Start conversation practice with native speakers");
            }
            case UPPER_INTERMEDIATE -> {
                recommendations.add("Refine your speaking and listening skills");
                recommendations.add("Study idioms and colloquial expressions");
                recommendations.add("Practice writing essays and formal communication");
            }
            case ADVANCED, PROFICIENT -> {
                recommendations.add("Engage with authentic materials (news, literature)");
                recommendations.add("Focus on nuanced language use and cultural context");
                recommendations.add("Consider teaching or professional language use");
            }
        }
        
        // Add specific weaknesses-based recommendations
        if (result.getWeaknesses() != null && !result.getWeaknesses().trim().isEmpty()) {
            recommendations.add("Focus on improving: " + result.getWeaknesses());
        }
        
        return recommendations;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    @Transactional
    private void generateRecommendations(PlacementTestResult result) {
        ProficiencyRating rating = result.getRating();
        double score = result.getOverallScore();
        
        // Generate strengths and weaknesses
        List<String> strengths = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();
        List<String> nextSteps = new ArrayList<>();
        
        if (score >= 80) {
            strengths.add("Strong overall language proficiency");
        }
        if (score >= 90) {
            strengths.add("Excellent accuracy in responses");
        } else if (score < 50) {
            weaknesses.add("Basic language structures need reinforcement");
        }
        
        // Generate next steps based on rating
        switch (rating) {
            case ABSOLUTE_BEGINNER, BEGINNER -> {
                nextSteps.add("Complete beginner-level courses");
                nextSteps.add("Practice basic vocabulary daily");
                nextSteps.add("Use pronunciation tools");
            }
            case ELEMENTARY -> {
                nextSteps.add("Enroll in elementary courses");
                nextSteps.add("Practice with interactive exercises");
                nextSteps.add("Join beginner conversation groups");
            }
            case INTERMEDIATE -> {
                nextSteps.add("Take intermediate courses");
                nextSteps.add("Read simple books and articles");
                nextSteps.add("Practice speaking with language partners");
            }
            case UPPER_INTERMEDIATE -> {
                nextSteps.add("Challenge yourself with advanced content");
                nextSteps.add("Focus on specific skill gaps");
                nextSteps.add("Consider certification exams");
            }
            case ADVANCED, PROFICIENT -> {
                nextSteps.add("Maintain skills with authentic materials");
                nextSteps.add("Consider advanced specialization");
                nextSteps.add("Help others learn the language");
            }
        }
        
        result.setStrengths(String.join("; ", strengths));
        result.setWeaknesses(String.join("; ", weaknesses));
        result.setNextSteps(String.join("; ", nextSteps));
    }
    
    @Transactional
    private void createLearningPathFromResult(PlacementTestResult result) {
        // Create adaptive learning path based on placement test results
        adaptiveLearningService.createOrUpdateLearningPath(
            result.getUser(),
            result.getPlacementTest().getLanguage(),
            result.getProficiencyLevel()
        );
        
        log.info("Created learning path for user {} based on placement test result", 
                result.getUser().getUsername());
    }
}
