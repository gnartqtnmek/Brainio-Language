package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.AITutorSession;
import com.example.Brainio.entity.AITutorSession.SessionStatus;
import com.example.Brainio.entity.AITutorSession.SessionType;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.AITutorSessionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AITutorService {
    
    private final AITutorSessionRepository sessionRepository;
    
    // ========== SESSION MANAGEMENT ==========
    
    @Transactional
    public AITutorSession startSession(User user, Language language, SessionType sessionType, String userQuery) {
        // Check if user has an active session
        if (sessionRepository.hasActiveSession(user)) {
            throw new IllegalStateException("User already has an active AI tutor session");
        }
        
        AITutorSession session = AITutorSession.builder()
            .user(user)
            .language(language)
            .sessionType(sessionType)
            .userQuery(userQuery)
            .conversationHistory("[]")
            .build();
        
        session = sessionRepository.save(session);
        
        // Generate initial AI response
        String initialResponse = generateInitialResponse(sessionType, userQuery, language);
        session.setTutorResponse(initialResponse);
        session.addMessage("user", userQuery);
        session.addMessage("tutor", initialResponse);
        
        log.info("Started AI tutor session for user {}: {}", user.getUsername(), sessionType);
        return sessionRepository.save(session);
    }
    
    @Transactional
    public AITutorSession sendMessage(Long sessionId, String userMessage) {
        AITutorSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new IllegalStateException("Session is not active");
        }
        
        // Add user message
        session.addMessage("user", userMessage);
        
        // Generate AI response
        String aiResponse = generateAIResponse(session, userMessage);
        session.setTutorResponse(aiResponse);
        session.addMessage("tutor", aiResponse);
        
        return sessionRepository.save(session);
    }
    
    @Transactional
    public AITutorSession endSession(Long sessionId, boolean resolved, int rating, String feedback) {
        AITutorSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        
        session.endSession(resolved);
        if (rating > 0) {
            session.rateSession(rating, feedback);
        }
        
        log.info("Ended AI tutor session {}: resolved={}, rating={}", sessionId, resolved, rating);
        return sessionRepository.save(session);
    }
    
    public List<AITutorSession> getUserSessions(User user) {
        return sessionRepository.findRecentSessions(user, LocalDateTime.now().minusDays(30));
    }
    
    public Optional<AITutorSession> getCurrentActiveSession(User user) {
        List<AITutorSession> activeSessions = sessionRepository
            .findByUserAndStatusOrderByUpdatedAtDesc(user, SessionStatus.ACTIVE);
        return activeSessions.isEmpty() ? Optional.empty() : Optional.of(activeSessions.get(0));
    }
    
    // ========== AI RESPONSE GENERATION ==========
    
    private String generateInitialResponse(SessionType sessionType, String userQuery, Language language) {
        return switch (sessionType) {
            case GENERAL_HELP -> generateGeneralHelpResponse(userQuery, language);
            case GRAMMAR_HELP -> generateGrammarHelpResponse(userQuery, language);
            case VOCABULARY_HELP -> generateVocabularyHelpResponse(userQuery, language);
            case PRONUNCIATION_HELP -> generatePronunciationHelpResponse(userQuery, language);
            case EXERCISE_HELP -> generateExerciseHelpResponse(userQuery, language);
            case CONVERSATION_PRACTICE -> generateConversationPracticeResponse(userQuery, language);
            case TRANSLATION_HELP -> generateTranslationHelpResponse(userQuery, language);
            case CULTURAL_CONTEXT -> generateCulturalContextResponse(userQuery, language);
            case STUDY_PLANNING -> generateStudyPlanningResponse(userQuery, language);
            case MOTIVATION -> generateMotivationResponse(userQuery, language);
        };
    }
    
    private String generateAIResponse(AITutorSession session, String userMessage) {
        // This is a simplified implementation. In a real system, this would integrate with
        // actual AI/ML services like OpenAI GPT, Google Bard, or custom trained models
        
        SessionType sessionType = session.getSessionType();
        Language language = session.getLanguage();
        
        // Generate contextual response based on conversation history and session type
        String response = switch (sessionType) {
            case GENERAL_HELP -> generateAdaptiveGeneralResponse(userMessage, language);
            case GRAMMAR_HELP -> generateAdaptiveGrammarResponse(userMessage, language);
            case VOCABULARY_HELP -> generateAdaptiveVocabularyResponse(userMessage, language);
            case PRONUNCIATION_HELP -> generateAdaptivePronunciationResponse(userMessage, language);
            case EXERCISE_HELP -> generateAdaptiveExerciseResponse(userMessage, language);
            case CONVERSATION_PRACTICE -> generateConversationResponse(userMessage, language);
            case TRANSLATION_HELP -> generateTranslationResponse(userMessage, language);
            case CULTURAL_CONTEXT -> generateCulturalResponse(userMessage, language);
            case STUDY_PLANNING -> generateStudyPlanResponse(userMessage, language);
            case MOTIVATION -> generateMotivationalResponse(userMessage, language);
        };
        
        return response + "\n\n" + generateFollowUpQuestions(sessionType, language);
    }
    
    // ========== SPECIFIC RESPONSE GENERATORS ==========
    
    private String generateGeneralHelpResponse(String query, Language language) {
        return String.format(
            "Hello! I'm your AI language tutor for %s. I'm here to help you with any questions about learning %s. " +
            "You asked: \"%s\"\n\n" +
            "I can help you with grammar, vocabulary, pronunciation, exercises, and much more. " +
            "How would you like to start?",
            language.getName(), language.getName(), query
        );
    }
    
    private String generateGrammarHelpResponse(String query, Language language) {
        return String.format(
            "I'd be happy to help you with %s grammar! You asked: \"%s\"\n\n" +
            "Let me break this down for you:\n" +
            "• Grammar rules in %s can be complex, but I'll explain them step by step\n" +
            "• I can provide examples and practice exercises\n" +
            "• Feel free to ask for clarification on any part\n\n" +
            "What specific grammar topic would you like to focus on?",
            language.getName(), query, language.getName()
        );
    }
    
    private String generateVocabularyHelpResponse(String query, Language language) {
        return String.format(
            "Great! I'm here to help expand your %s vocabulary. You asked: \"%s\"\n\n" +
            "For vocabulary learning, I can help you with:\n" +
            "• Word meanings and definitions\n" +
            "• Usage in context and example sentences\n" +
            "• Synonyms and related words\n" +
            "• Memory techniques and mnemonics\n\n" +
            "Which words or topics would you like to explore?",
            language.getName(), query
        );
    }
    
    private String generatePronunciationHelpResponse(String query, Language language) {
        return String.format(
            "I'll help you improve your %s pronunciation! You asked: \"%s\"\n\n" +
            "For pronunciation practice, I can provide:\n" +
            "• Phonetic transcriptions\n" +
            "• Tips for difficult sounds\n" +
            "• Common pronunciation mistakes to avoid\n" +
            "• Practice exercises\n\n" +
            "What sounds or words would you like to practice?",
            language.getName(), query
        );
    }
    
    private String generateExerciseHelpResponse(String query, Language language) {
        return String.format(
            "I'm here to help you with your %s exercises! You asked: \"%s\"\n\n" +
            "I can assist you by:\n" +
            "• Explaining exercise instructions\n" +
            "• Providing hints without giving away answers\n" +
            "• Explaining why certain answers are correct\n" +
            "• Offering additional practice\n\n" +
            "Which exercise are you working on?",
            language.getName(), query
        );
    }
    
    private String generateConversationPracticeResponse(String query, Language language) {
        return String.format(
            "Perfect! Let's practice conversation in %s. You said: \"%s\"\n\n" +
            "I'll respond naturally and help you practice:\n" +
            "• Real-world conversation scenarios\n" +
            "• Correct grammar and vocabulary usage\n" +
            "• Natural expressions and phrases\n\n" +
            "Let's start! How was your day?",
            language.getName(), query
        );
    }
    
    // ========== ADAPTIVE RESPONSE GENERATORS ==========
    
    private String generateAdaptiveGeneralResponse(String message, Language language) {
        // Analyze user's message and provide contextual help
        if (message.toLowerCase().contains("help") || message.toLowerCase().contains("confused")) {
            return "I understand you need help. Let me assist you step by step. What specifically is confusing you?";
        }
        if (message.toLowerCase().contains("difficult") || message.toLowerCase().contains("hard")) {
            return "I know learning can be challenging! Let's break this down into smaller, manageable pieces. What part feels most difficult?";
        }
        return "I'm here to help! Could you tell me more about what you'd like to learn or practice?";
    }
    
    private String generateAdaptiveGrammarResponse(String message, Language language) {
        // Pattern matching for common grammar questions
        if (message.toLowerCase().contains("verb") || message.toLowerCase().contains("tense")) {
            return "Verb tenses can be tricky! Let me help you understand the pattern. Which specific tense are you working with?";
        }
        if (message.toLowerCase().contains("sentence") || message.toLowerCase().contains("structure")) {
            return "Sentence structure is fundamental! Let's look at the basic pattern and build from there. Can you show me the sentence you're working on?";
        }
        return "Grammar questions are great for learning! What specific grammar point would you like me to explain?";
    }
    
    private String generateAdaptiveVocabularyResponse(String message, Language language) {
        return "That's a great vocabulary question! Let me help you understand and remember this word better. " +
               "Would you like me to provide example sentences or explain the context where this word is commonly used?";
    }
    
    private String generateAdaptivePronunciationResponse(String message, Language language) {
        return "Pronunciation is so important for communication! Let me guide you through the correct pronunciation. " +
               "Would you like me to break down the syllables or explain the mouth position for this sound?";
    }
    
    private String generateAdaptiveExerciseResponse(String message, Language language) {
        return "I can see you're working hard on this exercise! Let me provide a hint to guide you in the right direction " +
               "without giving away the answer. This will help you learn better!";
    }
    
    // ========== FOLLOW-UP GENERATORS ==========
    
    private String generateFollowUpQuestions(SessionType sessionType, Language language) {
        return switch (sessionType) {
            case GENERAL_HELP -> "What other aspects of " + language.getName() + " would you like to explore?";
            case GRAMMAR_HELP -> "Would you like to practice this grammar point with some exercises?";
            case VOCABULARY_HELP -> "Shall we practice using these words in sentences?";
            case PRONUNCIATION_HELP -> "Would you like to try pronouncing some practice words?";
            case EXERCISE_HELP -> "Do you have any other questions about this exercise?";
            case CONVERSATION_PRACTICE -> "What would you like to talk about next?";
            case TRANSLATION_HELP -> "Would you like to practice translating similar phrases?";
            case CULTURAL_CONTEXT -> "Are there other cultural aspects you're curious about?";
            case STUDY_PLANNING -> "What are your main learning goals for this week?";
            case MOTIVATION -> "What motivates you most in your language learning journey?";
        };
    }
    
    // ========== SESSION ANALYTICS ==========
    
    public Map<String, Object> getSessionAnalytics(User user) {
        Map<String, Object> analytics = new HashMap<>();
        
        List<AITutorSession> recentSessions = getUserSessions(user);
        analytics.put("totalSessions", recentSessions.size());
        
        List<AITutorSession> ratedSessions = sessionRepository.findRatedSessions(user);
        if (!ratedSessions.isEmpty()) {
            double avgRating = ratedSessions.stream()
                .mapToInt(AITutorSession::getHelpfulnessRating)
                .average()
                .orElse(0.0);
            analytics.put("averageRating", avgRating);
        }
        
        long completedSessions = recentSessions.stream()
            .filter(s -> s.getStatus() == SessionStatus.COMPLETED)
            .count();
        analytics.put("completedSessions", completedSessions);
        
        return analytics;
    }
    
    @Transactional
    public void cleanupInactiveSessions() {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusHours(2);
        List<AITutorSession> timedOutSessions = sessionRepository.findTimedOutSessions(timeoutThreshold);
        
        for (AITutorSession session : timedOutSessions) {
            session.setStatus(SessionStatus.TIMEOUT);
            sessionRepository.save(session);
        }
        
        log.info("Cleaned up {} inactive AI tutor sessions", timedOutSessions.size());
    }
    
    // Placeholder methods for specific response types
    private String generateTranslationHelpResponse(String query, Language language) {
        return "I'll help you with translation! " + query;
    }
    
    private String generateCulturalContextResponse(String query, Language language) {
        return "Let me explain the cultural context for " + language.getName() + ": " + query;
    }
    
    private String generateStudyPlanningResponse(String query, Language language) {
        return "I'll help you create a study plan for " + language.getName() + ": " + query;
    }
    
    private String generateMotivationResponse(String query, Language language) {
        return "You're doing great learning " + language.getName() + "! " + query;
    }
    
    private String generateConversationResponse(String message, Language language) {
        return "That's interesting! In " + language.getName() + ", we would say...";
    }
    
    private String generateTranslationResponse(String message, Language language) {
        return "Here's the translation and explanation...";
    }
    
    private String generateCulturalResponse(String message, Language language) {
        return "From a cultural perspective in " + language.getName() + " speaking countries...";
    }
    
    private String generateStudyPlanResponse(String message, Language language) {
        return "Based on your goals, here's what I recommend for studying " + language.getName() + "...";
    }
    
    private String generateMotivationalResponse(String message, Language language) {
        return "Keep up the excellent work! Learning " + language.getName() + " is a wonderful journey...";
    }
}
