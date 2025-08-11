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
@Table(name = "smart_recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SmartRecommendation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RecommendationEngine engine = RecommendationEngine.COLLABORATIVE_FILTERING;
    
    @Column(nullable = false, length = 300)
    private String title;
    
    @Column(length = 1000)
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String explanation; // Why this is recommended
    
    @Column(precision = 3)
    @Builder.Default
    private Double confidence = 0.0; // 0.0 - 1.0 (AI confidence)
    
    @Column(precision = 3)
    @Builder.Default
    private Double relevanceScore = 0.0; // 0.0 - 1.0 (relevance to user)
    
    @Column
    @Builder.Default
    private Integer priority = 5; // 1 (highest) - 10 (lowest)
    
    @Column(name = "target_type", length = 50)
    private String targetType; // "lesson", "exercise", "story", "course", etc.
    
    @Column(name = "target_id")
    private Long targetId; // ID of the recommended item
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON with additional recommendation data
    
    @Column
    @Builder.Default
    private Boolean isPersonalized = true;
    
    @Column
    @Builder.Default
    private Boolean isActive = true;
    
    @Column
    @Builder.Default
    private Boolean hasBeenSeen = false;
    
    @Column
    @Builder.Default
    private Boolean hasBeenClicked = false;
    
    @Column
    @Builder.Default
    private Boolean hasBeenDismissed = false;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "seen_at")
    private LocalDateTime seenAt;
    
    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;
    
    @Column(name = "dismissed_at")
    private LocalDateTime dismissedAt;
    
    // Recommendation Categories
    public enum RecommendationCategory {
        CONTENT("Content Recommendation", "Recommended learning content"),
        SKILL_IMPROVEMENT("Skill Improvement", "Recommendations to improve specific skills"),
        DIFFICULTY_ADJUSTMENT("Difficulty Adjustment", "Adjust learning difficulty"),
        STUDY_SCHEDULE("Study Schedule", "Optimize study timing and frequency"),
        SOCIAL_LEARNING("Social Learning", "Connect with other learners"),
        ACHIEVEMENT_UNLOCK("Achievement", "Opportunities to unlock achievements"),
        STREAK_MAINTENANCE("Streak Maintenance", "Maintain learning streak"),
        REVIEW_SCHEDULE("Review Schedule", "Schedule content review"),
        PERSONALIZED_PATH("Personalized Path", "Customized learning path"),
        MOTIVATION("Motivation", "Motivational content and goals");
        
        private final String displayName;
        private final String description;
        
        RecommendationCategory(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Recommendation Engines
    public enum RecommendationEngine {
        COLLABORATIVE_FILTERING("Collaborative Filtering", "Based on similar users"),
        CONTENT_BASED("Content-Based", "Based on user preferences"),
        HYBRID("Hybrid", "Combination of multiple approaches"),
        LEARNING_ANALYTICS("Learning Analytics", "Based on learning data analysis"),
        AI_NEURAL_NETWORK("AI Neural Network", "Deep learning recommendations"),
        RULE_BASED("Rule-Based", "Based on predefined rules"),
        REINFORCEMENT_LEARNING("Reinforcement Learning", "Adaptive based on feedback");
        
        private final String displayName;
        private final String description;
        
        RecommendationEngine(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Helper methods
    public void markAsSeen() {
        this.hasBeenSeen = true;
        this.seenAt = LocalDateTime.now();
    }
    
    public void markAsClicked() {
        this.hasBeenClicked = true;
        this.clickedAt = LocalDateTime.now();
    }
    
    public void dismiss() {
        this.hasBeenDismissed = true;
        this.dismissedAt = LocalDateTime.now();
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
    
    public boolean isHighRelevance() {
        return relevanceScore >= 0.7;
    }
    
    public String getEngagementStatus() {
        if (hasBeenDismissed) return "Dismissed";
        if (hasBeenClicked) return "Clicked";
        if (hasBeenSeen) return "Seen";
        return "New";
    }
    
    public double getEffectivenessScore() {
        // Calculate effectiveness based on engagement and confidence
        double baseScore = confidence * relevanceScore;
        if (hasBeenClicked) baseScore *= 1.5;
        if (hasBeenDismissed) baseScore *= 0.5;
        return Math.min(1.0, baseScore);
    }
}
