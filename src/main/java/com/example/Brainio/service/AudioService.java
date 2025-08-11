package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Audio;
import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.SpeechResult;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.AudioRepository;
import com.example.Brainio.repository.SpeechResultRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AudioService {
    
    private final AudioRepository audioRepository;
    private final SpeechResultRepository speechResultRepository;
    
    // ========== AUDIO MANAGEMENT ==========
    
    @Transactional
    public Audio createAudio(String text, Language language, Audio.AudioType type, String audioUrl) {
        // Check if audio already exists for this text and language
        List<Audio> existingAudio = audioRepository.findByTextIgnoreCaseAndLanguageAndIsActiveTrue(text, language);
        if (!existingAudio.isEmpty()) {
            log.info("Reusing existing audio for text: {}", text);
            return existingAudio.get(0);
        }
        
        Audio audio = Audio.builder()
                .text(text)
                .language(language)
                .type(type)
                .audioUrl(audioUrl)
                .duration(estimateAudioDuration(text)) // Simple estimation
                .speaker(getDefaultSpeaker(language))
                .isActive(true)
                .build();
        
        return audioRepository.save(audio);
    }
    
    public Optional<Audio> findAudioById(Long id) {
        return audioRepository.findById(id);
    }
    
    public List<Audio> findAudioByLanguageAndType(Language language, Audio.AudioType type) {
        return audioRepository.findByLanguageAndTypeAndIsActiveTrue(language, type);
    }
    
    public List<Audio> getRandomAudioForPractice(Language language, Audio.AudioType type, int limit) {
        return audioRepository.findRandomAudioForPractice(language.getId(), type.name(), limit);
    }
    
    public List<Audio> searchAudioByText(String searchTerm) {
        return audioRepository.searchByText(searchTerm);
    }
    
    // ========== SPEECH RECOGNITION & ANALYSIS ==========
    
    @Transactional
    public SpeechResult processSpeechSubmission(User user, Exercise exercise, String recordedAudioUrl, String transcribedText) {
        // Analyze speech quality
        SpeechAnalysisResult analysis = analyzeSpeech(exercise, transcribedText);
        
        SpeechResult result = SpeechResult.builder()
                .user(user)
                .exercise(exercise)
                .recordedAudioUrl(recordedAudioUrl)
                .transcribedText(transcribedText)
                .accuracyScore(analysis.getAccuracyScore())
                .pronunciationScore(analysis.getPronunciationScore())
                .fluencyScore(analysis.getFluencyScore())
                .feedback(analysis.getFeedback())
                .detailedAnalysis(analysis.getDetailedAnalysis())
                .build();
        
        return speechResultRepository.save(result);
    }
    
    public List<SpeechResult> getUserSpeechHistory(User user) {
        return speechResultRepository.findByUserOrderByRecordedAtDesc(user);
    }
    
    public Optional<SpeechResult> getBestSpeechResult(User user, Exercise exercise) {
        return speechResultRepository.findBestResultForExercise(user, exercise);
    }
    
    public SpeechStatistics getUserSpeechStatistics(User user) {
        Double avgAccuracy = speechResultRepository.getAverageAccuracyScore(user);
        Double avgPronunciation = speechResultRepository.getAveragePronunciationScore(user);
        Double avgFluency = speechResultRepository.getAverageFluencyScore(user);
        Long totalAttempts = speechResultRepository.countSpeechExercisesCompleted(user);
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        Long todaysSessions = speechResultRepository.countTodaysSpeechSessions(user, startOfDay, endOfDay);
        
        return SpeechStatistics.builder()
                .averageAccuracy(avgAccuracy != null ? avgAccuracy : 0.0)
                .averagePronunciation(avgPronunciation != null ? avgPronunciation : 0.0)
                .averageFluency(avgFluency != null ? avgFluency : 0.0)
                .totalAttempts(totalAttempts)
                .todaysSessions(todaysSessions)
                .build();
    }
    
    // ========== HELPER METHODS ==========
    
    private Integer estimateAudioDuration(String text) {
        // Simple estimation: ~150 words per minute
        int wordCount = text.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil(wordCount / 2.5)); // seconds
    }
    
    private String getDefaultSpeaker(Language language) {
        // Return default speaker based on language
        return switch (language.getCode().toLowerCase()) {
            case "en" -> "native_female";
            case "es" -> "native_male";
            case "fr" -> "native_female";
            case "de" -> "native_male";
            case "it" -> "native_female";
            case "pt" -> "native_male";
            case "ja" -> "native_female";
            case "ko" -> "native_female";
            default -> "female";
        };
    }
    
    private SpeechAnalysisResult analyzeSpeech(Exercise exercise, String transcribedText) {
        String expectedText = exercise.getCorrectAnswer();
        if (expectedText == null) expectedText = exercise.getQuestion();
        
        // Calculate accuracy based on text similarity
        double accuracy = calculateTextSimilarity(expectedText, transcribedText);
        
        // Pronunciation score (simplified - in real app use speech recognition API)
        double pronunciation = calculatePronunciationScore(expectedText, transcribedText);
        
        // Fluency score (based on speech patterns)
        double fluency = calculateFluencyScore(transcribedText);
        
        String feedback = generateFeedback(accuracy, pronunciation, fluency);
        String detailedAnalysis = generateDetailedAnalysis(expectedText, transcribedText);
        
        return SpeechAnalysisResult.builder()
                .accuracyScore(accuracy)
                .pronunciationScore(pronunciation)
                .fluencyScore(fluency)
                .feedback(feedback)
                .detailedAnalysis(detailedAnalysis)
                .build();
    }
    
    private double calculateTextSimilarity(String expected, String actual) {
        if (expected == null || actual == null) return 0.0;
        
        expected = expected.toLowerCase().trim();
        actual = actual.toLowerCase().trim();
        
        if (expected.equals(actual)) return 100.0;
        
        // Simple Levenshtein distance-based similarity
        int distance = levenshteinDistance(expected, actual);
        int maxLength = Math.max(expected.length(), actual.length());
        
        if (maxLength == 0) return 100.0;
        
        return Math.max(0.0, 100.0 * (1.0 - (double) distance / maxLength));
    }
    
    private double calculatePronunciationScore(String expected, String actual) {
        // Simplified pronunciation scoring
        // In production, use Google Speech-to-Text or Azure Speech API
        double similarity = calculateTextSimilarity(expected, actual);
        return Math.min(100.0, similarity + 10.0); // Slight boost for pronunciation
    }
    
    private double calculateFluencyScore(String transcribed) {
        // Simplified fluency calculation
        if (transcribed == null || transcribed.trim().isEmpty()) return 0.0;
        
        // Basic metrics: word count, sentence structure
        String[] words = transcribed.trim().split("\\s+");
        int wordCount = words.length;
        
        // More words generally indicate better fluency (up to a point)
        double baseScore = Math.min(80.0, wordCount * 10.0);
        
        // Bonus for proper sentence structure
        if (transcribed.contains(".") || transcribed.contains("!") || transcribed.contains("?")) {
            baseScore += 10.0;
        }
        
        return Math.min(100.0, baseScore);
    }
    
    private String generateFeedback(double accuracy, double pronunciation, double fluency) {
        StringBuilder feedback = new StringBuilder();
        
        if (accuracy >= 90) {
            feedback.append("Excellent accuracy! ");
        } else if (accuracy >= 70) {
            feedback.append("Good accuracy, keep practicing! ");
        } else {
            feedback.append("Focus on accuracy - try speaking more clearly. ");
        }
        
        if (pronunciation >= 90) {
            feedback.append("Perfect pronunciation! ");
        } else if (pronunciation >= 70) {
            feedback.append("Good pronunciation, minor improvements needed. ");
        } else {
            feedback.append("Work on pronunciation - listen to native speakers. ");
        }
        
        if (fluency >= 90) {
            feedback.append("Very fluent speech!");
        } else if (fluency >= 70) {
            feedback.append("Good fluency, try to speak more naturally.");
        } else {
            feedback.append("Practice speaking more to improve fluency.");
        }
        
        return feedback.toString();
    }
    
    private String generateDetailedAnalysis(String expected, String actual) {
        // Return JSON-like analysis (in production, use proper JSON)
        return String.format("""
            {
                "expected": "%s",
                "actual": "%s", 
                "wordCount": %d,
                "similarities": ["word-level analysis would go here"],
                "improvements": ["specific suggestions for improvement"]
            }
            """, expected, actual, actual != null ? actual.split("\\s+").length : 0);
    }
    
    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        
        for (int i = 0; i <= a.length(); i++) {
            for (int j = 0; j <= b.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(dp[i - 1][j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1),
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
                }
            }
        }
        return dp[a.length()][b.length()];
    }
    
    // ========== INNER CLASSES ==========
    
    @lombok.Builder
    @lombok.Data
    public static class SpeechAnalysisResult {
        private double accuracyScore;
        private double pronunciationScore;
        private double fluencyScore;
        private String feedback;
        private String detailedAnalysis;
    }
    
    @lombok.Builder
    @lombok.Data
    public static class SpeechStatistics {
        private double averageAccuracy;
        private double averagePronunciation;
        private double averageFluency;
        private long totalAttempts;
        private long todaysSessions;
    }
}
