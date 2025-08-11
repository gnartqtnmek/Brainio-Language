package com.example.Brainio.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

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
@Table(name = "adaptive_recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdaptiveRecommendation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationType type;
    
    @Column(name = "target_id", nullable = false)
    private Long targetId; // Exercise, Lesson, Story, or Course ID
    
    @Column(length = 500)
    private String reason; // Why this is recommended
    
    @Column(precision = 3)
    @Builder.Default
    private Double confidence = 0.0; // 0.0 - 1.0 (AI confidence in recommendation)
    
    @Column
    @Builder.Default
    private Integer priority = 5; // 1 (highest) - 10 (lowest)
    
    @Column
    @Builder.Default
    private Boolean acted = false; // User has acted on this recommendation
    
    @Column
    @Builder.Default
    private Boolean isActive = true;
    
    @Column
    private String metadata; // JSON with additional recommendation data
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "acted_at")
    private LocalDateTime actedAt;
    
    // Recommendation Types
    public enum RecommendationType {
        LESSON("Recommended Lesson", "Take this lesson to improve"),
        EXERCISE("Practice Exercise", "Practice this specific exercise"),
        STORY("Story Reading", "Read this story for comprehension"),
        REVIEW("Review Material", "Review previously learned content"),
        PLACEMENT_TEST("Placement Test", "Take a placement test"),
        SKILL_PRACTICE("Skill Practice", "Focus on specific skill"),
        DAILY_GOAL("Daily Goal", "Complete your daily learning goal"),
        STREAK_RECOVERY("Streak Recovery", "Get back on track with your streak"),
        ACHIEVEMENT_UNLOCK("Achievement", "You're close to unlocking this"),
        SOCIAL_ACTIVITY("Social Activity", "Join friends in learning"),
        DIFFICULTY_ADJUSTMENT("Difficulty Adjustment", "Content difficulty adjustment"),
        BREAK_SUGGESTION("Take a Break", "Consider taking a learning break");
        
        private final String displayName;
        private final String description;
        
        RecommendationType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Helper methods
    public void markAsActed() {
        this.acted = true;
        this.actedAt = LocalDateTime.now();
    }
    
    public void markAsExpired() {
        this.isActive = false;
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isHighPriority() {
        return priority <= 3;
    }
    
    public boolean isHighConfidence() {
        return confidence >= 0.8;
    }
    
    public String getPriorityLevel() {
        if (priority <= 2) return "Critical";
        if (priority <= 4) return "High";
        if (priority <= 6) return "Medium";
        if (priority <= 8) return "Low";
        return "Optional";
    }
    
    public void adjustPriority(int adjustment) {
        this.priority = Math.max(1, Math.min(10, this.priority + adjustment));
    }
}
