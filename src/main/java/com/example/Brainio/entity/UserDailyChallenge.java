package com.example.Brainio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_daily_challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDailyChallenge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_challenge_id", nullable = false)
    private DailyChallenge challenge;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer currentProgress = 0;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;
    
    private LocalDateTime completedAt;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime startedAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime lastUpdated = LocalDateTime.now();
    
    // Helper method to check if challenge is completed
    public void updateProgress(Integer progress) {
        this.currentProgress = progress;
        this.lastUpdated = LocalDateTime.now();
        
        if (progress >= challenge.getTargetValue() && !completed) {
            this.completed = true;
            this.completedAt = LocalDateTime.now();
        }
    }
    
    // Calculate progress percentage
    public Double getProgressPercentage() {
        if (challenge.getTargetValue() == 0) return 100.0;
        return Math.min(100.0, (currentProgress.doubleValue() / challenge.getTargetValue()) * 100);
    }
    
    // Add unique constraint to prevent duplicate challenges per user per day
    @Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "daily_challenge_id"})
    })
    public static class UserDailyChallengeConstraint {}
}
