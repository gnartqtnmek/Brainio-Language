package com.example.Brainio.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.ExerciseOption;
import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.SpeechResult;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.ExerciseOptionRepository;
import com.example.Brainio.repository.ExerciseRepository;
import com.example.Brainio.repository.LessonRepository;
import com.example.Brainio.repository.SpeechResultRepository;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExerciseService {
    
    private final ExerciseRepository exerciseRepository;
    private final LessonRepository lessonRepository;
    private final ExerciseOptionRepository exerciseOptionRepository;
    private final SpeechResultRepository speechResultRepository;
    
    // ========== EXISTING METHODS ==========
    
    public List<Exercise> getAllExercises() {
        return exerciseRepository.findAll();
    }
    
    public List<Exercise> getExercisesByLesson(Long lessonId) {
        return exerciseRepository.findByLessonIdOrderByOrderNumber(lessonId);
    }
    
    public List<Exercise> getActiveExercises() {
        return exerciseRepository.findAll().stream()
                .filter(Exercise::getIsActive)
                .toList();
    }
    
    public Optional<Exercise> getExerciseById(Long exerciseId) {
        return exerciseRepository.findById(exerciseId);
    }
    
    public Exercise createExercise(Exercise exercise) {
        // Validate lesson exists
        if (exercise.getLesson() != null && exercise.getLesson().getId() != null) {
            lessonRepository.findById(exercise.getLesson().getId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        }
        
        return exerciseRepository.save(exercise);
    }
    
    public Exercise updateExercise(Long exerciseId, Exercise updatedExercise) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        exercise.setQuestion(updatedExercise.getQuestion());
        exercise.setInstruction(updatedExercise.getInstruction());
        exercise.setImage(updatedExercise.getImage());
        exercise.setType(updatedExercise.getType());
        exercise.setOrderNumber(updatedExercise.getOrderNumber());
        exercise.setIsActive(updatedExercise.getIsActive());
        exercise.setCorrectAnswer(updatedExercise.getCorrectAnswer());
        exercise.setExplanation(updatedExercise.getExplanation());
        exercise.setPoints(updatedExercise.getPoints());
        
        return exerciseRepository.save(exercise);
    }
    
    public void deleteExercise(Long exerciseId) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        // Check if exercise has options
        List<ExerciseOption> options = exerciseOptionRepository.findByExerciseIdOrderByOrderNumber(exerciseId);
        if (!options.isEmpty()) {
            throw new RuntimeException("Cannot delete exercise with existing options");
        }
        
        exerciseRepository.delete(exercise);
    }
    
    public void toggleExerciseStatus(Long exerciseId) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        exercise.setIsActive(!exercise.getIsActive());
        exerciseRepository.save(exercise);
    }
    
    public List<Exercise> searchExercises(String keyword) {
        return exerciseRepository.findAll().stream()
                .filter(exercise -> exercise.getQuestion().toLowerCase().contains(keyword.toLowerCase()) ||
                                (exercise.getInstruction() != null && exercise.getInstruction().toLowerCase().contains(keyword.toLowerCase())))
                .toList();
    }
    
    public long getTotalExerciseCount() {
        return exerciseRepository.count();
    }
    
    public long getActiveExerciseCount() {
        return exerciseRepository.findAll().stream()
                .filter(Exercise::getIsActive)
                .count();
    }
    
    public List<Exercise> getExercisesByStatus(boolean isActive) {
        return exerciseRepository.findAll().stream()
                .filter(exercise -> exercise.getIsActive() == isActive)
                .toList();
    }
    
    public List<Exercise> getExercisesByLessonAndType(Long lessonId, Exercise.ExerciseType type) {
        Optional<Lesson> lesson = lessonRepository.findById(lessonId);
        if (lesson.isPresent()) {
            return exerciseRepository.findByLessonAndType(lesson.get(), type);
        }
        return List.of();
    }
    
    public List<Exercise> getActiveExercisesByLesson(Long lessonId) {
        Optional<Lesson> lesson = lessonRepository.findById(lessonId);
        if (lesson.isPresent()) {
            return exerciseRepository.findByLessonAndIsActiveTrue(lesson.get());
        }
        return List.of();
    }
    
    // ========== NEW METHODS FOR APICONTROLLER ==========
    
    public List<ExerciseOption> getExerciseOptions(Long exerciseId) {
        return exerciseOptionRepository.findByExerciseIdOrderByOrderNumber(exerciseId);
    }
    
    public ExerciseSubmissionResult submitAnswer(Long exerciseId, String userAnswer, User user) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        boolean isCorrect = exercise.getCorrectAnswer().equalsIgnoreCase(userAnswer.trim());
        int pointsEarned = isCorrect ? exercise.getPoints() : 0;
        
        return ExerciseSubmissionResult.builder()
                .correct(isCorrect)
                .pointsEarned(pointsEarned)
                .correctAnswer(exercise.getCorrectAnswer())
                .explanation(exercise.getExplanation())
                .build();
    }
    
    public SpeechResult submitSpeechExercise(Long exerciseId, String recordedAudioUrl, String transcribedText, User user) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        // For demo purposes, generate mock scores
        // In production, this would call a real speech recognition service
        double accuracyScore = Math.random() * 40 + 60; // 60-100
        double pronunciationScore = Math.random() * 30 + 70; // 70-100
        double fluencyScore = Math.random() * 25 + 75; // 75-100
        double overallScore = (accuracyScore + pronunciationScore + fluencyScore) / 3;
        
        String feedback = generateSpeechFeedback(overallScore);
        
        SpeechResult result = SpeechResult.builder()
                .user(user)
                .exercise(exercise)
                .recordedAudioUrl(recordedAudioUrl)
                .transcribedText(transcribedText)
                .accuracyScore(accuracyScore)
                .pronunciationScore(pronunciationScore)
                .fluencyScore(fluencyScore)
                .feedback(feedback)
                .build();
        
        return speechResultRepository.save(result);
    }
    
    private String generateSpeechFeedback(double overallScore) {
        if (overallScore >= 90) {
            return "Excellent pronunciation! You're speaking like a native!";
        } else if (overallScore >= 80) {
            return "Great job! Your pronunciation is very good with minor improvements needed.";
        } else if (overallScore >= 70) {
            return "Good effort! Focus on clear pronunciation and rhythm.";
        } else if (overallScore >= 60) {
            return "Keep practicing! Work on basic pronunciation patterns.";
        } else {
            return "More practice needed. Focus on fundamental sounds and word stress.";
        }
    }
    
    // ========== INNER CLASSES ==========
    
    @Builder
    @Data
    public static class ExerciseSubmissionResult {
        private boolean correct;
        private int pointsEarned;
        private String correctAnswer;
        private String explanation;
    }
}
