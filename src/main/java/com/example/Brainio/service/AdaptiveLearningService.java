package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.AdaptiveRecommendation;
import com.example.Brainio.entity.AdaptiveRecommendation.RecommendationType;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.LearningPath;
import com.example.Brainio.entity.SkillAssessment;
import com.example.Brainio.entity.SkillAssessment.SkillType;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.AdaptiveRecommendationRepository;
import com.example.Brainio.repository.LearningPathRepository;
import com.example.Brainio.repository.SkillAssessmentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdaptiveLearningService {
    
    private final LearningPathRepository learningPathRepository;
    private final SkillAssessmentRepository skillAssessmentRepository;
    private final AdaptiveRecommendationRepository recommendationRepository;
    
    // ========== LEARNING PATH MANAGEMENT ==========
    
    @Transactional
    public LearningPath createOrUpdateLearningPath(User user, Language language, Double initialProficiency) {
        Optional<LearningPath> existingPath = learningPathRepository
            .findByUserAndLanguageAndIsActiveTrue(user, language);
        
        if (existingPath.isPresent()) {
            LearningPath path = existingPath.get();
            path.updateProficiency(initialProficiency);
            return learningPathRepository.save(path);
        }
        
        LearningPath newPath = LearningPath.builder()
            .user(user)
            .language(language)
            .pathData(generateInitialPathData(user, language))
            .difficultyLevel(calculateInitialDifficulty(initialProficiency))
            .currentProficiency(initialProficiency)
            .nextRecommendedAction("lesson")
            .build();
            
        return learningPathRepository.save(newPath);
    }
    
    @Transactional
    public void adaptLearningPath(User user, Language language, boolean exerciseSuccess, double performanceScore) {
        Optional<LearningPath> pathOpt = learningPathRepository
            .findByUserAndLanguageAndIsActiveTrue(user, language);
            
        if (pathOpt.isEmpty()) return;
        
        LearningPath path = pathOpt.get();
        
        // Adjust difficulty based on performance
        if (exerciseSuccess && performanceScore > 0.8) {
            path.incrementDifficulty();
        } else if (!exerciseSuccess || performanceScore < 0.4) {
            path.decrementDifficulty();
        }
        
        // Update proficiency with weighted average
        double newProficiency = (path.getCurrentProficiency() * 0.8) + (performanceScore * 0.2);
        path.updateProficiency(newProficiency);
        
        // Update path recommendations
        updatePathRecommendations(path);
        
        learningPathRepository.save(path);
        log.info("Adapted learning path for user {} in {}: difficulty={}, proficiency={}", 
                user.getUsername(), language.getName(), path.getDifficultyLevel(), newProficiency);
    }
    
    public List<LearningPath> getUserLearningPaths(User user) {
        return learningPathRepository.findByUserAndIsActiveTrueOrderByUpdatedAtDesc(user);
    }
    
    public Optional<LearningPath> getLearningPath(User user, Language language) {
        return learningPathRepository.findByUserAndLanguageAndIsActiveTrue(user, language);
    }
    
    // ========== SKILL ASSESSMENT ==========
    
    @Transactional
    public SkillAssessment updateSkillAssessment(User user, Language language, SkillType skillType, boolean correct) {
        Optional<SkillAssessment> assessmentOpt = skillAssessmentRepository
            .findByUserAndSkillTypeAndLanguage(user, skillType, language);
        
        SkillAssessment assessment;
        if (assessmentOpt.isPresent()) {
            assessment = assessmentOpt.get();
        } else {
            assessment = SkillAssessment.builder()
                .user(user)
                .language(language)
                .skillType(skillType)
                .build();
        }
        
        assessment.updateScore(correct);
        assessment = skillAssessmentRepository.save(assessment);
        
        // Generate recommendations based on assessment
        generateSkillBasedRecommendations(assessment);
        
        log.info("Updated skill assessment: {} {} {} - Score: {}", 
                user.getUsername(), language.getName(), skillType, assessment.getProficiencyScore());
        
        return assessment;
    }
    
    public List<SkillAssessment> getUserSkillAssessments(User user, Language language) {
        return skillAssessmentRepository.findByUserAndLanguageOrderByProficiencyScoreDesc(user, language);
    }
    
    public List<SkillAssessment> getWeakSkills(User user) {
        return skillAssessmentRepository.findWeakSkills(user);
    }
    
    public List<SkillAssessment> getStrongSkills(User user) {
        return skillAssessmentRepository.findStrongSkills(user);
    }
    
    public List<SkillType> findSkillGaps(User user, Language language) {
        // Get all assessed skills for user and language
        List<SkillAssessment> assessedSkills = skillAssessmentRepository
            .findByUserAndLanguageOrderByProficiencyScoreDesc(user, language);
        
        // Get assessed skill types
        List<SkillType> assessedTypes = assessedSkills.stream()
            .map(SkillAssessment::getSkillType)
            .toList();
        
        // Find gaps by comparing with all available skill types
        return Arrays.stream(SkillType.values())
            .filter(skillType -> !assessedTypes.contains(skillType))
            .toList();
    }
    
    // ========== RECOMMENDATIONS ==========
    
    @Transactional
    public AdaptiveRecommendation createRecommendation(User user, RecommendationType type, Long targetId, 
                                                      String reason, Double confidence, Integer priority) {
        // Check if similar recommendation already exists
        if (recommendationRepository.existsSimilarRecommendation(user, type, targetId)) {
            log.debug("Similar recommendation already exists for user {}", user.getUsername());
            return null;
        }
        
        AdaptiveRecommendation recommendation = AdaptiveRecommendation.builder()
            .user(user)
            .type(type)
            .targetId(targetId)
            .reason(reason)
            .confidence(confidence)
            .priority(priority)
            .expiresAt(LocalDateTime.now().plusDays(7)) // Recommendations expire after 1 week
            .build();
            
        return recommendationRepository.save(recommendation);
    }
    
    public List<AdaptiveRecommendation> getUserRecommendations(User user) {
        return recommendationRepository.findByUserAndIsActiveTrueOrderByPriorityAscCreatedAtDesc(user);
    }
    
    public List<AdaptiveRecommendation> getHighPriorityRecommendations(User user) {
        return recommendationRepository.findHighPriorityRecommendations(user);
    }
    
    @Transactional
    public void markRecommendationAsActed(Long recommendationId) {
        recommendationRepository.findById(recommendationId).ifPresent(rec -> {
            rec.markAsActed();
            recommendationRepository.save(rec);
        });
    }
    
    @Transactional
    public void cleanupExpiredRecommendations() {
        recommendationRepository.markExpiredRecommendations(LocalDateTime.now());
        log.info("Cleaned up expired recommendations");
    }
    
    // ========== AI-POWERED ANALYSIS ==========
    
    public Map<String, Object> analyzeUserProgress(User user, Language language) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Get learning path
        Optional<LearningPath> pathOpt = getLearningPath(user, language);
        if (pathOpt.isPresent()) {
            LearningPath path = pathOpt.get();
            analysis.put("overallProficiency", path.getCurrentProficiency());
            analysis.put("difficultyLevel", path.getDifficultyLevel());
            analysis.put("progressPercentage", calculateProgressPercentage(path));
            analysis.put("readyForAdvancement", path.isReadyForAdvancement());
            analysis.put("needsReview", path.needsReview());
        }
        
        // Get skill assessments
        List<SkillAssessment> skills = getUserSkillAssessments(user, language);
        analysis.put("skillCount", skills.size());
        analysis.put("strongSkills", skills.stream().filter(SkillAssessment::isStrongSkill).count());
        analysis.put("weakSkills", skills.stream().filter(SkillAssessment::needsImprovement).count());
        
        // Calculate average skill proficiency
        Double avgSkillProficiency = skillAssessmentRepository.getAverageSkillProficiency(user);
        analysis.put("averageSkillProficiency", avgSkillProficiency != null ? avgSkillProficiency : 0.0);
        
        // Get recommendations
        List<AdaptiveRecommendation> recommendations = getUserRecommendations(user);
        analysis.put("totalRecommendations", recommendations.size());
        analysis.put("highPriorityRecommendations", 
                    recommendations.stream().filter(AdaptiveRecommendation::isHighPriority).count());
        
        return analysis;
    }
    
    public List<String> generateLearningInsights(User user, Language language) {
        List<String> insights = new ArrayList<>();
        
        Map<String, Object> analysis = analyzeUserProgress(user, language);
        double proficiency = (Double) analysis.getOrDefault("overallProficiency", 0.0);
        long weakSkills = (Long) analysis.getOrDefault("weakSkills", 0L);
        long strongSkills = (Long) analysis.getOrDefault("strongSkills", 0L);
        
        // Generate insights based on analysis
        if (proficiency >= 0.8) {
            insights.add("🎉 Excellent progress! You're mastering " + language.getName() + ".");
        } else if (proficiency >= 0.6) {
            insights.add("📈 Good progress in " + language.getName() + ". Keep practicing!");
        } else if (proficiency >= 0.4) {
            insights.add("🌱 You're building a solid foundation in " + language.getName() + ".");
        } else {
            insights.add("🚀 Starting your " + language.getName() + " journey. Focus on basics!");
        }
        
        if (weakSkills > strongSkills) {
            insights.add("💪 Focus on strengthening weak skills for balanced improvement.");
        } else if (strongSkills > 3) {
            insights.add("⭐ You have strong skills! Consider advanced challenges.");
        }
        
        // Time-based insights
        Optional<LearningPath> pathOpt = getLearningPath(user, language);
        if (pathOpt.isPresent()) {
            LearningPath path = pathOpt.get();
            if (path.getLastAdaptedAt() != null && 
                path.getLastAdaptedAt().isBefore(LocalDateTime.now().minusDays(3))) {
                insights.add("⏰ You haven't practiced in a while. Come back to maintain your streak!");
            }
        }
        
        return insights;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private String generateInitialPathData(User user, Language language) {
        // Generate initial JSON path data based on user and language
        return """
            {
                "startDate": "%s",
                "estimatedCompletionWeeks": 12,
                "focusAreas": ["vocabulary", "grammar", "listening"],
                "adaptationHistory": []
            }
            """.formatted(LocalDateTime.now().toString());
    }
    
    private Double calculateInitialDifficulty(Double proficiency) {
        if (proficiency >= 0.8) return 2.5;
        if (proficiency >= 0.6) return 2.0;
        if (proficiency >= 0.4) return 1.5;
        return 1.0;
    }
    
    private void updatePathRecommendations(LearningPath path) {
        if (path.needsReview()) {
            path.setNextRecommendedAction("review");
        } else if (path.isReadyForAdvancement()) {
            path.setNextRecommendedAction("test");
        } else {
            path.setNextRecommendedAction("lesson");
        }
    }
    
    private Double calculateProgressPercentage(LearningPath path) {
        if (path.getTotalLessonsPlanned() == 0) return 0.0;
        return (double) path.getCompletedLessons() / path.getTotalLessonsPlanned() * 100.0;
    }
    
    @Transactional
    private void generateSkillBasedRecommendations(SkillAssessment assessment) {
        if (assessment.needsImprovement()) {
            createRecommendation(
                assessment.getUser(),
                RecommendationType.SKILL_PRACTICE,
                assessment.getId(),
                "Practice " + assessment.getSkillType().getDisplayName() + " to improve proficiency",
                0.8,
                2
            );
        } else if (assessment.isStrongSkill()) {
            createRecommendation(
                assessment.getUser(),
                RecommendationType.LESSON,
                assessment.getId(),
                "You're strong in " + assessment.getSkillType().getDisplayName() + ". Try advanced content!",
                0.9,
                5
            );
        }
    }
}
