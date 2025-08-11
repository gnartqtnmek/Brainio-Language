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
@Table(name = "placement_test_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementTestResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "placement_test_id", nullable = false)
    private PlacementTest placementTest;
    
    @Column(precision = 5)
    @Builder.Default
    private Double overallScore = 0.0; // 0.0 - 100.0
    
    @Column(precision = 3)
    @Builder.Default
    private Double proficiencyLevel = 0.0; // 0.0 - 1.0 (mapped from score)
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProficiencyRating rating = ProficiencyRating.BEGINNER;
    
    @Column
    @Builder.Default
    private Integer correctAnswers = 0;
    
    @Column
    @Builder.Default
    private Integer totalQuestions = 0;
    
    @Column
    @Builder.Default
    private Integer timeSpentMinutes = 0;
    
    @Column(columnDefinition = "TEXT")
    private String skillBreakdown; // JSON with skill-specific scores
    
    @Column(columnDefinition = "TEXT")
    private String recommendations; // JSON with personalized recommendations
    
    @Column(columnDefinition = "TEXT")
    private String detailedResults; // JSON with question-by-question results
    
    @Column(length = 1000)
    private String strengths; // User's strong areas
    
    @Column(length = 1000)
    private String weaknesses; // Areas needing improvement
    
    @Column(length = 1000)
    private String nextSteps; // Recommended learning path
    
    @Column
    @Builder.Default
    private Boolean isCompleted = false;
    
    @CreationTimestamp
    @Column(name = "taken_at", nullable = false)
    private LocalDateTime takenAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    // Proficiency Ratings (CEFR-inspired)
    public enum ProficiencyRating {
        ABSOLUTE_BEGINNER("A0", "Absolute Beginner", 0, 20),
        BEGINNER("A1", "Beginner", 21, 40),
        ELEMENTARY("A2", "Elementary", 41, 55),
        INTERMEDIATE("B1", "Intermediate", 56, 70),
        UPPER_INTERMEDIATE("B2", "Upper-Intermediate", 71, 85),
        ADVANCED("C1", "Advanced", 86, 95),
        PROFICIENT("C2", "Proficient", 96, 100);
        
        private final String code;
        private final String displayName;
        private final int minScore;
        private final int maxScore;
        
        ProficiencyRating(String code, String displayName, int minScore, int maxScore) {
            this.code = code;
            this.displayName = displayName;
            this.minScore = minScore;
            this.maxScore = maxScore;
        }
        
        public String getCode() { return code; }
        public String getDisplayName() { return displayName; }
        public int getMinScore() { return minScore; }
        public int getMaxScore() { return maxScore; }
        
        public static ProficiencyRating fromScore(double score) {
            for (ProficiencyRating rating : values()) {
                if (score >= rating.minScore && score <= rating.maxScore) {
                    return rating;
                }
            }
            return ABSOLUTE_BEGINNER;
        }
    }
    
    // Helper methods
    public void completeTest() {
        this.isCompleted = true;
        this.completedAt = LocalDateTime.now();
        this.rating = ProficiencyRating.fromScore(overallScore);
        this.proficiencyLevel = overallScore / 100.0;
    }
    
    public double getAccuracyPercentage() {
        if (totalQuestions == 0) return 0.0;
        return (double) correctAnswers / totalQuestions * 100.0;
    }
    
    public String getPerformanceSummary() {
        return String.format("%s level (%.1f%% - %d/%d correct)", 
                           rating.getDisplayName(), 
                           overallScore, 
                           correctAnswers, 
                           totalQuestions);
    }
    
    public boolean isHighPerformance() {
        return overallScore >= 80.0;
    }
    
    public boolean needsRetake() {
        return overallScore < 30.0 || 
               (takenAt != null && takenAt.isBefore(LocalDateTime.now().minusMonths(6)));
    }
    
    public int getRecommendedStartingLevel() {
        return switch (rating) {
            case ABSOLUTE_BEGINNER, BEGINNER -> 1;
            case ELEMENTARY -> 2;
            case INTERMEDIATE -> 3;
            case UPPER_INTERMEDIATE -> 4;
            case ADVANCED, PROFICIENT -> 5;
        };
    }
}
