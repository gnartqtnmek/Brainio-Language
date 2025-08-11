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
@Table(name = "user_achievements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAchievement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievement achievement;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime unlockedAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isDisplayed = true; // Whether to show in profile
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isNotified = false; // Whether user has been notified
    
    @Column(columnDefinition = "TEXT")
    private String unlockMessage; // Custom message when unlocked
    
    // Add unique constraint to prevent duplicate achievements
    @Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "achievement_id"})
    })
    public static class UserAchievementConstraint {}
}
