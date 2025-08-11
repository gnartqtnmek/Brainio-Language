package com.example.Brainio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "story_progress")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoryProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer currentSlide = 0; // Current slide/page in the story
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer score = 0; // Score from story comprehension questions
    
    @Column(nullable = false)
    @Builder.Default
    private Integer timeSpentMinutes = 0; // Time spent reading
    
    @Column(nullable = false)
    @Builder.Default
    private Integer correctAnswers = 0; // Correct comprehension answers
    
    @Column(nullable = false)
    @Builder.Default
    private Integer totalQuestions = 0; // Total comprehension questions attempted
    
    private LocalDateTime startedAt;
    
    private LocalDateTime completedAt;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime lastReadAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // Calculate reading progress percentage
    public Double getProgressPercentage() {
        if (story == null || story.getTotalSlides() == 0) return 0.0;
        return Math.min(100.0, (currentSlide.doubleValue() / story.getTotalSlides()) * 100.0);
    }
    
    // Calculate comprehension accuracy
    public Double getComprehensionAccuracy() {
        if (totalQuestions == 0) return 0.0;
        return (correctAnswers.doubleValue() / totalQuestions) * 100.0;
    }
    
    // Mark story as completed
    public void completeStory() {
        this.completed = true;
        this.completedAt = LocalDateTime.now();
        this.currentSlide = story != null ? story.getTotalSlides() : currentSlide;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Update reading progress
    public void updateProgress(Integer slideNumber) {
        this.currentSlide = Math.max(this.currentSlide, slideNumber);
        this.lastReadAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // Auto-complete if reached the end
        if (story != null && currentSlide >= story.getTotalSlides() && !completed) {
            completeStory();
        }
    }
    
    // Add constraint to prevent duplicate progress records
    @Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "story_id"})
    })
    public static class StoryProgressConstraint {}
}
