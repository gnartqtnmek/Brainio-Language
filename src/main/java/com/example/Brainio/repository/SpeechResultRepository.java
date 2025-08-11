package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.SpeechResult;
import com.example.Brainio.entity.User;

@Repository
public interface SpeechResultRepository extends JpaRepository<SpeechResult, Long> {
    
    // Find user's speech results for specific exercise
    List<SpeechResult> findByUserAndExerciseOrderByRecordedAtDesc(User user, Exercise exercise);
    
    // Find user's latest speech result for exercise
    Optional<SpeechResult> findTopByUserAndExerciseOrderByRecordedAtDesc(User user, Exercise exercise);
    
    // Find all speech results for user
    List<SpeechResult> findByUserOrderByRecordedAtDesc(User user);
    
    // Find speech results within date range
    List<SpeechResult> findByUserAndRecordedAtBetween(User user, LocalDateTime startDate, LocalDateTime endDate);
    
    // Calculate average pronunciation score for user
    @Query("SELECT AVG(sr.pronunciationScore) FROM SpeechResult sr WHERE sr.user = :user AND sr.pronunciationScore IS NOT NULL")
    Double getAveragePronunciationScore(@Param("user") User user);
    
    // Calculate average accuracy score for user
    @Query("SELECT AVG(sr.accuracyScore) FROM SpeechResult sr WHERE sr.user = :user AND sr.accuracyScore IS NOT NULL")
    Double getAverageAccuracyScore(@Param("user") User user);
    
    // Calculate average fluency score for user
    @Query("SELECT AVG(sr.fluencyScore) FROM SpeechResult sr WHERE sr.user = :user AND sr.fluencyScore IS NOT NULL")
    Double getAverageFluencyScore(@Param("user") User user);
    
    // Count speech exercises completed by user
    @Query("SELECT COUNT(DISTINCT sr.exercise) FROM SpeechResult sr WHERE sr.user = :user")
    Long countSpeechExercisesCompleted(@Param("user") User user);
    
    // Find user's best speech result for exercise
    @Query("SELECT sr FROM SpeechResult sr WHERE sr.user = :user AND sr.exercise = :exercise ORDER BY sr.accuracyScore DESC, sr.pronunciationScore DESC LIMIT 1")
    Optional<SpeechResult> findBestResultForExercise(@Param("user") User user, @Param("exercise") Exercise exercise);
    
    // Count speech practice sessions today
    @Query("SELECT COUNT(sr) FROM SpeechResult sr WHERE sr.user = :user AND sr.recordedAt >= :startOfDay AND sr.recordedAt < :endOfDay")
    Long countTodaysSpeechSessions(@Param("user") User user, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
}
