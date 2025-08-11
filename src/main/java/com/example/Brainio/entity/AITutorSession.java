package com.example.Brainio.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ai_tutor_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AITutorSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SessionType sessionType = SessionType.GENERAL_HELP;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SessionStatus status = SessionStatus.ACTIVE;
    
    @Column(length = 500)
    private String userQuery; // What the user asked for help with
    
    @Column(columnDefinition = "TEXT")
    private String conversationHistory; // JSON array of messages
    
    @Column(columnDefinition = "TEXT")
    private String tutorResponse; // Latest AI response
    
    @Column(columnDefinition = "TEXT")
    private String contextData; // JSON with relevant context (exercise, lesson, etc.)
    
    @Column
    @Builder.Default
    private Integer messageCount = 0;
    
    @Column
    @Builder.Default
    private Integer helpfulnessRating = 0; // 1-5 user feedback
    
    @Column(length = 1000)
    private String userFeedback; // User's feedback on the session
    
    @Column
    @Builder.Default
    private Boolean isResolved = false;
    
    @CreationTimestamp
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "ended_at")
    private LocalDateTime endedAt;
    
    // Session Types
    public enum SessionType {
        GENERAL_HELP("General Help", "General language learning assistance"),
        GRAMMAR_HELP("Grammar Help", "Help with grammar rules and usage"),
        VOCABULARY_HELP("Vocabulary Help", "Help with word meanings and usage"),
        PRONUNCIATION_HELP("Pronunciation Help", "Help with pronunciation and speaking"),
        EXERCISE_HELP("Exercise Help", "Help with specific exercises"),
        CONVERSATION_PRACTICE("Conversation Practice", "Practice conversations with AI"),
        TRANSLATION_HELP("Translation Help", "Help with translation and meaning"),
        CULTURAL_CONTEXT("Cultural Context", "Explanation of cultural context"),
        STUDY_PLANNING("Study Planning", "Help with learning path and goals"),
        MOTIVATION("Motivation", "Motivational support and encouragement");
        
        private final String displayName;
        private final String description;
        
        SessionType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Session Status
    public enum SessionStatus {
        ACTIVE("Active", "Session is ongoing"),
        COMPLETED("Completed", "Session completed successfully"),
        ABANDONED("Abandoned", "User left without completing"),
        ESCALATED("Escalated", "Needs human intervention"),
        TIMEOUT("Timeout", "Session timed out");
        
        private final String displayName;
        private final String description;
        
        SessionStatus(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Helper methods
    public void addMessage(String sender, String message) {
        messageCount++;
        updatedAt = LocalDateTime.now();
        
        // In real implementation, would properly append to JSON array
        if (conversationHistory == null) {
            conversationHistory = "[]";
        }
    }
    
    public void endSession(boolean resolved) {
        this.status = resolved ? SessionStatus.COMPLETED : SessionStatus.ABANDONED;
        this.isResolved = resolved;
        this.endedAt = LocalDateTime.now();
    }
    
    public void rateSession(int rating, String feedback) {
        this.helpfulnessRating = Math.max(1, Math.min(5, rating));
        this.userFeedback = feedback;
    }
    
    public boolean isLongSession() {
        return messageCount > 10;
    }
    
    public boolean isRecentlyActive() {
        return updatedAt.isAfter(LocalDateTime.now().minusMinutes(30));
    }
    
    public int getDurationMinutes() {
        LocalDateTime end = endedAt != null ? endedAt : LocalDateTime.now();
        return (int) java.time.Duration.between(startedAt, end).toMinutes();
    }
}
