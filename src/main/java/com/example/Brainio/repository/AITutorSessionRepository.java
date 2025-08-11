package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.AITutorSession;
import com.example.Brainio.entity.AITutorSession.SessionStatus;
import com.example.Brainio.entity.AITutorSession.SessionType;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.User;

@Repository
public interface AITutorSessionRepository extends JpaRepository<AITutorSession, Long> {
    
    // Find user's active sessions
    List<AITutorSession> findByUserAndStatusOrderByUpdatedAtDesc(User user, SessionStatus status);
    
    // Find user's recent sessions
    @Query("SELECT ats FROM AITutorSession ats WHERE ats.user = :user AND " +
           "ats.startedAt >= :since ORDER BY ats.startedAt DESC")
    List<AITutorSession> findRecentSessions(@Param("user") User user, 
                                          @Param("since") LocalDateTime since);
    
    // Find sessions by type and language
    List<AITutorSession> findByUserAndLanguageAndSessionTypeOrderByStartedAtDesc(
        User user, Language language, SessionType sessionType);
    
    // Find completed sessions with ratings
    @Query("SELECT ats FROM AITutorSession ats WHERE ats.user = :user AND " +
           "ats.status = 'COMPLETED' AND ats.helpfulnessRating > 0 " +
           "ORDER BY ats.endedAt DESC")
    List<AITutorSession> findRatedSessions(@Param("user") User user);
    
    // Find long sessions (high engagement)
    @Query("SELECT ats FROM AITutorSession ats WHERE ats.messageCount >= :minMessages " +
           "ORDER BY ats.messageCount DESC")
    List<AITutorSession> findHighEngagementSessions(@Param("minMessages") Integer minMessages);
    
    // Find sessions needing timeout cleanup
    @Query("SELECT ats FROM AITutorSession ats WHERE ats.status = 'ACTIVE' AND " +
           "ats.updatedAt < :timeoutThreshold")
    List<AITutorSession> findTimedOutSessions(@Param("timeoutThreshold") LocalDateTime timeoutThreshold);
    
    // Get average session duration
    @Query("SELECT AVG(TIMESTAMPDIFF(MINUTE, ats.startedAt, ats.endedAt)) FROM AITutorSession ats " +
           "WHERE ats.status = 'COMPLETED' AND ats.endedAt IS NOT NULL")
    Double getAverageSessionDurationMinutes();
    
    // Get session statistics by type
    @Query("SELECT ats.sessionType, COUNT(ats), AVG(ats.helpfulnessRating) " +
           "FROM AITutorSession ats WHERE ats.status = 'COMPLETED' " +
           "GROUP BY ats.sessionType")
    List<Object[]> getSessionStatsByType();
    
    // Count sessions by user and language
    @Query("SELECT COUNT(ats) FROM AITutorSession ats WHERE ats.user = :user AND ats.language = :language")
    Long countSessionsByUserAndLanguage(@Param("user") User user, @Param("language") Language language);
    
    // Find most helpful sessions
    @Query("SELECT ats FROM AITutorSession ats WHERE ats.helpfulnessRating >= 4 " +
           "ORDER BY ats.helpfulnessRating DESC, ats.endedAt DESC")
    List<AITutorSession> findMostHelpfulSessions();
    
    // Find users with most sessions
    @Query("SELECT ats.user, COUNT(ats) FROM AITutorSession ats " +
           "GROUP BY ats.user ORDER BY COUNT(ats) DESC")
    List<Object[]> findMostActiveUsers();
    
    // Check if user has active session
    @Query("SELECT COUNT(ats) > 0 FROM AITutorSession ats WHERE ats.user = :user AND ats.status = 'ACTIVE'")
    boolean hasActiveSession(@Param("user") User user);
    
    // Find user's current active session
    Optional<AITutorSession> findByUserAndStatusAndUpdatedAtAfter(
        User user, SessionStatus status, LocalDateTime since);
}
