package com.example.Brainio.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "club_challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClubChallenge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChallengeType type;
    
    @Column(nullable = false)
    private Integer targetValue; // Target to achieve (points, lessons, etc.)
    
    @Column(nullable = false)
    private LocalDateTime startDate;
    
    @Column(nullable = false)
    private LocalDateTime endDate;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer rewardPoints = 100; // XP reward for completion
    
    @Column(length = 50)
    @Builder.Default
    private String difficulty = "medium"; // easy, medium, hard
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ChallengeStatus status = ChallengeStatus.ACTIVE;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer participantCount = 0;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer completionCount = 0;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "challenge", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ClubChallengeParticipation> participations;
    
    public enum ChallengeType {
        CLUB_XP_GOAL("Earn collective XP"),
        MEMBER_PARTICIPATION("Get members to participate"),
        STREAK_CHALLENGE("Maintain club streak"),
        LESSON_MARATHON("Complete lessons together"),
        STORY_READING("Read stories as a club"),
        PRONUNCIATION_CONTEST("Pronunciation competition"),
        SPEED_CHALLENGE("Speed learning challenge"),
        WEEKLY_GOAL("Weekly club goal"),
        MONTHLY_MILESTONE("Monthly milestone"),
        VERSUS_CLUB("Club vs Club competition");
        
        private final String description;
        
        ChallengeType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum ChallengeStatus {
        ACTIVE,     // Challenge is running
        COMPLETED,  // Challenge ended
        CANCELLED,  // Challenge was cancelled
        PENDING     // Challenge hasn't started yet
    }
    
    // Helper methods
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return status == ChallengeStatus.ACTIVE && 
               now.isAfter(startDate) && 
               now.isBefore(endDate);
    }
    
    public boolean hasStarted() {
        return LocalDateTime.now().isAfter(startDate);
    }
    
    public boolean hasEnded() {
        return LocalDateTime.now().isAfter(endDate);
    }
    
    public long getDaysRemaining() {
        if (hasEnded()) return 0;
        return java.time.Duration.between(LocalDateTime.now(), endDate).toDays();
    }
    
    public long getHoursRemaining() {
        if (hasEnded()) return 0;
        return java.time.Duration.between(LocalDateTime.now(), endDate).toHours();
    }
    
    public Double getCompletionRate() {
        if (participantCount == 0) return 0.0;
        return (completionCount.doubleValue() / participantCount) * 100.0;
    }
    
    public void incrementParticipant() {
        this.participantCount++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void incrementCompletion() {
        this.completionCount++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void complete() {
        this.status = ChallengeStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void cancel() {
        this.status = ChallengeStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }
}
