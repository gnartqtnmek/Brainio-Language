package com.example.Brainio.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "learning_paths")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPath {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pathData; // JSON containing adaptive algorithm data
    
    @Column(precision = 3)
    @Builder.Default
    private Double difficultyLevel = 1.0; // 0.1 - 3.0
    
    @Column(precision = 3)
    @Builder.Default
    private Double currentProficiency = 0.0; // 0.0 - 1.0
    
    @Column
    @Builder.Default
    private Integer completedLessons = 0;
    
    @Column
    @Builder.Default
    private Integer totalLessonsPlanned = 0;
    
    @Column
    @Builder.Default
    private Boolean isActive = true;
    
    @Column
    private String nextRecommendedAction; // "lesson", "review", "practice", "test"
    
    @Column
    private Long nextRecommendedId; // ID of recommended lesson/exercise
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false) 
    private LocalDateTime updatedAt;
    
    @Column(name = "last_adapted_at")
    private LocalDateTime lastAdaptedAt;
    
    // Helper methods
    public void updateProficiency(Double newScore) {
        this.currentProficiency = Math.max(0.0, Math.min(1.0, newScore));
        this.lastAdaptedAt = LocalDateTime.now();
    }
    
    public void incrementDifficulty() {
        this.difficultyLevel = Math.min(3.0, this.difficultyLevel + 0.1);
        this.lastAdaptedAt = LocalDateTime.now();
    }
    
    public void decrementDifficulty() {
        this.difficultyLevel = Math.max(0.1, this.difficultyLevel - 0.1);
        this.lastAdaptedAt = LocalDateTime.now();
    }
    
    public boolean isReadyForAdvancement() {
        return currentProficiency >= 0.8 && completedLessons >= 5;
    }
    
    public boolean needsReview() {
        return currentProficiency < 0.6;
    }
}
