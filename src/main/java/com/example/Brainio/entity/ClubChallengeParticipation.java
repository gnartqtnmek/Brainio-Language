package com.example.Brainio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "club_challenge_participations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"challenge_id", "user_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClubChallengeParticipation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenge_id", nullable = false)
    private ClubChallenge challenge;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer currentProgress = 0; // Current progress towards target
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer pointsEarned = 0; // Points contributed to challenge
    
    @Column(nullable = false)
    @Builder.Default
    private Integer rank = 1; // Rank among participants (1 = best)
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ParticipationStatus status = ParticipationStatus.ACTIVE;
    
    private LocalDateTime completedAt;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime joinedAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime lastActiveAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(columnDefinition = "TEXT")
    private String notes; // Optional notes or messages
    
    public enum ParticipationStatus {
        ACTIVE,     // Actively participating
        COMPLETED,  // Completed the challenge
        DROPPED,    // Dropped out of challenge
        BANNED      // Banned from challenge
    }
    
    // Helper methods
    public boolean isActive() {
        return status == ParticipationStatus.ACTIVE;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public Double getProgressPercentage() {
        if (challenge.getTargetValue() == 0) return 100.0;
        return Math.min(100.0, (currentProgress.doubleValue() / challenge.getTargetValue()) * 100);
    }
    
    public void updateProgress(Integer progress) {
        this.currentProgress = progress;
        this.lastActiveAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // Auto-complete if target reached
        if (progress >= challenge.getTargetValue() && !completed) {
            complete();
        }
    }
    
    public void addProgress(Integer increment) {
        updateProgress(this.currentProgress + increment);
    }
    
    public void complete() {
        this.completed = true;
        this.status = ParticipationStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void drop() {
        this.status = ParticipationStatus.DROPPED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void ban() {
        this.status = ParticipationStatus.BANNED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateRank(Integer newRank) {
        this.rank = newRank;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addPoints(Integer points) {
        this.pointsEarned += points;
        this.lastActiveAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public long getDaysRemaining() {
        if (challenge.hasEnded()) return 0;
        return challenge.getDaysRemaining();
    }
    
    public boolean canStillComplete() {
        return isActive() && !challenge.hasEnded() && !completed;
    }
}
