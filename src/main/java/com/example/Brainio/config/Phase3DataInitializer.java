package com.example.Brainio.config;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.PlacementTest;
import com.example.Brainio.entity.PlacementTest.TestType;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.LanguageRepository;
import com.example.Brainio.repository.PlacementTestRepository;
import com.example.Brainio.repository.UserRepository;
import com.example.Brainio.service.AdaptiveLearningService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Order(4) // Run after Phase 1 and Phase 2 initializers
@RequiredArgsConstructor
@Slf4j
public class Phase3DataInitializer implements CommandLineRunner {
    
    private final PlacementTestRepository placementTestRepository;
    private final LanguageRepository languageRepository;
    private final UserRepository userRepository;
    private final AdaptiveLearningService adaptiveLearningService;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        try {
            log.info("🚀 Starting Phase 3 data initialization...");
            
            // Initialize placement tests
            if (placementTestRepository.count() == 0) {
                initializePlacementTests();
                log.info("✅ Phase 3: Placement tests initialized");
            }
            
            // Initialize sample learning paths for existing users
            initializeSampleLearningPaths();
            log.info("✅ Phase 3: Sample learning paths initialized");
            
            log.info("🎉 Phase 3 data initialization completed successfully!");
            
        } catch (Exception e) {
            log.error("❌ Error during Phase 3 data initialization", e);
            throw e;
        }
    }
    
    private void initializePlacementTests() {
        List<Language> languages = languageRepository.findAll();
        
        for (Language language : languages) {
            createPlacementTestsForLanguage(language);
        }
        
        log.info("Created placement tests for {} languages", languages.size());
    }
    
    private void createPlacementTestsForLanguage(Language language) {
        List<PlacementTest> tests = List.of(
            // Quick Assessment
            PlacementTest.builder()
                .language(language)
                .title("Quick " + language.getName() + " Assessment")
                .description("A quick 5-minute assessment to determine your basic level")
                .testType(TestType.QUICK)
                .estimatedMinutes(5)
                .totalQuestions(10)
                .difficultyLevel(1)
                .instructions(createQuickTestInstructions())
                .scoringRubric(createBasicScoringRubric())
                .build(),
            
            // Comprehensive Test
            PlacementTest.builder()
                .language(language)
                .title("Comprehensive " + language.getName() + " Placement Test")
                .description("A thorough assessment covering all language skills")
                .testType(TestType.COMPREHENSIVE)
                .estimatedMinutes(20)
                .totalQuestions(30)
                .difficultyLevel(3)
                .instructions(createComprehensiveTestInstructions())
                .scoringRubric(createComprehensiveScoringRubric())
                .build(),
            
            // Vocabulary Test
            PlacementTest.builder()
                .language(language)
                .title(language.getName() + " Vocabulary Assessment")
                .description("Focused assessment of vocabulary knowledge")
                .testType(TestType.VOCABULARY)
                .estimatedMinutes(10)
                .totalQuestions(20)
                .difficultyLevel(2)
                .instructions(createVocabularyTestInstructions())
                .scoringRubric(createSkillSpecificScoringRubric())
                .build(),
            
            // Grammar Test
            PlacementTest.builder()
                .language(language)
                .title(language.getName() + " Grammar Assessment")
                .description("Assessment of grammar understanding and usage")
                .testType(TestType.GRAMMAR)
                .estimatedMinutes(12)
                .totalQuestions(18)
                .difficultyLevel(2)
                .instructions(createGrammarTestInstructions())
                .scoringRubric(createSkillSpecificScoringRubric())
                .build(),
            
            // Listening Test
            PlacementTest.builder()
                .language(language)
                .title(language.getName() + " Listening Comprehension Test")
                .description("Audio-based listening comprehension assessment")
                .testType(TestType.LISTENING)
                .estimatedMinutes(15)
                .totalQuestions(15)
                .difficultyLevel(3)
                .instructions(createListeningTestInstructions())
                .scoringRubric(createSkillSpecificScoringRubric())
                .build(),
            
            // Adaptive Test
            PlacementTest.builder()
                .language(language)
                .title("Adaptive " + language.getName() + " Assessment")
                .description("AI-powered adaptive test that adjusts to your level")
                .testType(TestType.ADAPTIVE)
                .estimatedMinutes(15)
                .totalQuestions(25)
                .difficultyLevel(2)
                .instructions(createAdaptiveTestInstructions())
                .scoringRubric(createAdaptiveScoringRubric())
                .build()
        );
        
        placementTestRepository.saveAll(tests);
        log.info("Created {} placement tests for {}", tests.size(), language.getName());
    }
    
    private void initializeSampleLearningPaths() {
        List<User> users = userRepository.findAll();
        List<Language> languages = languageRepository.findAll();
        
        int pathsCreated = 0;
        for (User user : users) {
            // Skip system users
            if (user.getRole() == User.Role.SYSTEM_ADMIN) continue;
            
            // Create learning path for first language (usually English)
            if (!languages.isEmpty()) {
                Language primaryLanguage = languages.get(0);
                try {
                    adaptiveLearningService.createOrUpdateLearningPath(user, primaryLanguage, 0.3);
                    pathsCreated++;
                } catch (Exception e) {
                    log.warn("Failed to create learning path for user {}: {}", user.getUsername(), e.getMessage());
                }
            }
        }
        
        log.info("Created {} sample learning paths", pathsCreated);
    }
    
    // ========== TEST INSTRUCTIONS ==========
    
    private String createQuickTestInstructions() {
        return """
            {
                "instructions": [
                    "This is a quick 5-minute assessment",
                    "Answer all 10 questions to the best of your ability",
                    "Don't worry if you don't know some answers",
                    "This helps us understand your current level",
                    "Click 'Start Test' when you're ready"
                ],
                "timeLimit": 300,
                "canSkip": true,
                "showProgress": true
            }
            """;
    }
    
    private String createComprehensiveTestInstructions() {
        return """
            {
                "instructions": [
                    "This comprehensive test covers all language skills",
                    "You have 20 minutes to complete 30 questions",
                    "Questions include vocabulary, grammar, reading, and listening",
                    "Take your time and answer carefully",
                    "Your results will create a personalized learning plan"
                ],
                "timeLimit": 1200,
                "canSkip": false,
                "showProgress": true,
                "sections": ["vocabulary", "grammar", "reading", "listening"]
            }
            """;
    }
    
    private String createVocabularyTestInstructions() {
        return """
            {
                "instructions": [
                    "This test focuses on vocabulary knowledge",
                    "Choose the best definition or translation",
                    "10 minutes for 20 questions",
                    "Consider context when choosing answers"
                ],
                "timeLimit": 600,
                "canSkip": true,
                "showProgress": true,
                "focusArea": "vocabulary"
            }
            """;
    }
    
    private String createGrammarTestInstructions() {
        return """
            {
                "instructions": [
                    "This test assesses grammar understanding",
                    "Choose the grammatically correct option",
                    "12 minutes for 18 questions",
                    "Pay attention to verb tenses and sentence structure"
                ],
                "timeLimit": 720,
                "canSkip": true,
                "showProgress": true,
                "focusArea": "grammar"
            }
            """;
    }
    
    private String createListeningTestInstructions() {
        return """
            {
                "instructions": [
                    "This test evaluates listening comprehension",
                    "Listen carefully to audio clips",
                    "You can replay each clip twice",
                    "15 minutes for 15 questions",
                    "Use headphones for best results"
                ],
                "timeLimit": 900,
                "canSkip": false,
                "showProgress": true,
                "focusArea": "listening",
                "audioRequired": true
            }
            """;
    }
    
    private String createAdaptiveTestInstructions() {
        return """
            {
                "instructions": [
                    "This adaptive test adjusts to your level",
                    "Questions become easier or harder based on your answers",
                    "15 minutes for up to 25 questions",
                    "Test may end early if your level is determined",
                    "Answer honestly for best results"
                ],
                "timeLimit": 900,
                "canSkip": false,
                "showProgress": false,
                "adaptive": true,
                "maxQuestions": 25,
                "minQuestions": 15
            }
            """;
    }
    
    // ========== SCORING RUBRICS ==========
    
    private String createBasicScoringRubric() {
        return """
            {
                "scoringMethod": "percentage",
                "passingScore": 60,
                "levels": {
                    "0-30": "A0 - Absolute Beginner",
                    "31-50": "A1 - Beginner", 
                    "51-70": "A2 - Elementary",
                    "71-85": "B1 - Intermediate",
                    "86-95": "B2 - Upper-Intermediate",
                    "96-100": "C1 - Advanced"
                },
                "recommendations": {
                    "A0": "Start with basic vocabulary and phrases",
                    "A1": "Focus on fundamental grammar and everyday vocabulary",
                    "A2": "Build confidence with intermediate grammar",
                    "B1": "Practice complex structures and expand vocabulary",
                    "B2": "Refine skills and prepare for advanced topics",
                    "C1": "Master nuanced language use"
                }
            }
            """;
    }
    
    private String createComprehensiveScoringRubric() {
        return """
            {
                "scoringMethod": "weighted",
                "sections": {
                    "vocabulary": {"weight": 0.25, "minScore": 0},
                    "grammar": {"weight": 0.25, "minScore": 0},
                    "reading": {"weight": 0.25, "minScore": 0},
                    "listening": {"weight": 0.25, "minScore": 0}
                },
                "overallLevels": {
                    "0-25": "A0 - Absolute Beginner",
                    "26-45": "A1 - Beginner",
                    "46-60": "A2 - Elementary", 
                    "61-75": "B1 - Intermediate",
                    "76-90": "B2 - Upper-Intermediate",
                    "91-100": "C1+ - Advanced"
                },
                "skillAnalysis": true,
                "detailedFeedback": true
            }
            """;
    }
    
    private String createSkillSpecificScoringRubric() {
        return """
            {
                "scoringMethod": "skill-focused",
                "passingScore": 65,
                "skillLevels": {
                    "0-40": "Needs Significant Improvement",
                    "41-60": "Below Average",
                    "61-75": "Average",
                    "76-90": "Above Average", 
                    "91-100": "Excellent"
                },
                "recommendations": {
                    "0-40": "Focus intensive practice on this skill",
                    "41-60": "Regular practice needed",
                    "61-75": "Good foundation, continue practicing",
                    "76-90": "Strong skill, maintain with light practice",
                    "91-100": "Excellent skill, challenge yourself with advanced content"
                }
            }
            """;
    }
    
    private String createAdaptiveScoringRubric() {
        return """
            {
                "scoringMethod": "adaptive",
                "algorithm": "item-response-theory",
                "confidenceThreshold": 0.8,
                "difficultyRange": {
                    "min": 0.1,
                    "max": 3.0,
                    "step": 0.1
                },
                "terminationCriteria": {
                    "maxQuestions": 25,
                    "minQuestions": 15,
                    "confidenceLevel": 0.9,
                    "standardError": 0.3
                },
                "levelMapping": {
                    "theta < -2.0": "A0",
                    "-2.0 <= theta < -1.0": "A1",
                    "-1.0 <= theta < 0.0": "A2", 
                    "0.0 <= theta < 1.0": "B1",
                    "1.0 <= theta < 2.0": "B2",
                    "theta >= 2.0": "C1+"
                }
            }
            """;
    }
}
