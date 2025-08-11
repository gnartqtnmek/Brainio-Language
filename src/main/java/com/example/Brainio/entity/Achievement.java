package com.example.Brainio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "achievements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Achievement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(length = 500)
    private String iconUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AchievementType type;
    
    @Column(nullable = false)
    private Integer requirement; // Target value (points, days, lessons, etc.)
    
    @Column(length = 50)
    @Builder.Default
    private String badgeColor = "gold"; // gold, silver, bronze, blue, purple
    
    @Column(nullable = false)
    @Builder.Default
    private Integer rewardPoints = 50; // XP reward for unlocking
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public enum AchievementType {
        // Streak-based achievements
        STREAK_MILESTONE("Maintain learning streak"),
        
        // Points-based achievements  
        POINTS_MILESTONE("Earn total points"),
        
        // Learning activity achievements
        LESSONS_COMPLETED("Complete lessons"),
        EXERCISES_COMPLETED("Complete exercises"),
        PERFECT_LESSON("Get 100% score in lesson"),
        STORY_READER("Complete stories"),
        
        // Time-based achievements
        EARLY_BIRD("Study before 9 AM"),
        NIGHT_OWL("Study after 10 PM"),
        WEEKEND_WARRIOR("Study on weekends"),
        SPEED_LEARNER("Complete lesson quickly"),
        
        // Social achievements
        FRIEND_MAKER("Add friends"),
        CLUB_MEMBER("Join clubs"),
        HELPFUL_FRIEND("Help friends learn"),
        
        // Language achievements
        LANGUAGE_LOVER("Start multiple languages"),
        PRONUNCIATION_MASTER("Excel at pronunciation"),
        LISTENING_EXPERT("Excel at listening"),
        GRAMMAR_GURU("Excel at grammar"),
        
        // Special achievements
        COMEBACK_KID("Return after break"),
        PERFECTIONIST("Maintain high accuracy"),
        EXPLORER("Try all exercise types"),
        CHALLENGER("Complete daily challenges");
        
        private final String description;
        
        AchievementType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
