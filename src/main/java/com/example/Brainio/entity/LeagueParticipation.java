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
@Table(name = "league_participations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"league_id", "user_id", "week_start"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeagueParticipation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private LocalDateTime weekStart; // Start of the league week
    
    @Column(nullable = false)
    private LocalDateTime weekEnd; // End of the league week
    
    @Column(nullable = false)
    @Builder.Default
    private Integer weeklyPoints = 0; // Points earned this week
    
    @Column(nullable = false)
    @Builder.Default
    private Integer currentRank = 1; // Current rank in the league (1 = first place)
    
    @Column(nullable = false)
    @Builder.Default
    private Integer previousRank = 1; // Rank at start of week
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ParticipationStatus status = ParticipationStatus.ACTIVE;
    
    @Enumerated(EnumType.STRING)
    private WeeklyResult result; // Result at end of week
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime joinedAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime lastActiveAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public enum ParticipationStatus {
        ACTIVE,     // Currently participating
        COMPLETED,  // Week completed
        PROMOTED,   // Promoted to higher league
        RELEGATED,  // Demoted to lower league
        FROZEN      // Account frozen/inactive
    }
    
    public enum WeeklyResult {
        PROMOTED,           // Promoted to higher league
        STAYED,             // Remained in same league
        RELEGATED,          // Demoted to lower league
        DIAMOND_WINNER,     // Won Diamond League (highest achievement)
        TOP_10,             // Finished in top 10
        TOP_50              // Finished in top 50%
    }
    
    // Helper methods
    public boolean isActive() {
        return status == ParticipationStatus.ACTIVE;
    }
    
    public boolean isWeekCompleted() {
        return LocalDateTime.now().isAfter(weekEnd);
    }
    
    public void addPoints(Integer points) {
        this.weeklyPoints += points;
        this.lastActiveAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateRank(Integer newRank) {
        this.previousRank = this.currentRank;
        this.currentRank = newRank;
        this.updatedAt = LocalDateTime.now();
    }
    
    public Integer getRankChange() {
        return previousRank - currentRank; // Positive = rank improved
    }
    
    public boolean isRankImproved() {
        return getRankChange() > 0;
    }
    
    public void complete(WeeklyResult weeklyResult) {
        this.status = ParticipationStatus.COMPLETED;
        this.result = weeklyResult;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void promote() {
        this.status = ParticipationStatus.PROMOTED;
        this.result = WeeklyResult.PROMOTED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void relegate() {
        this.status = ParticipationStatus.RELEGATED;
        this.result = WeeklyResult.RELEGATED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public long getDaysRemaining() {
        if (isWeekCompleted()) return 0;
        return java.time.Duration.between(LocalDateTime.now(), weekEnd).toDays();
    }
    
    public long getHoursRemaining() {
        if (isWeekCompleted()) return 0;
        return java.time.Duration.between(LocalDateTime.now(), weekEnd).toHours();
    }
}
