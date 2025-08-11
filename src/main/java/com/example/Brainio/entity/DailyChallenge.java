package com.example.Brainio.entity;

import java.time.LocalDate;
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
@Table(name = "daily_challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyChallenge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDate challengeDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChallengeType type;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private Integer targetValue; // Target number to achieve
    
    @Column(nullable = false)
    @Builder.Default
    private Integer rewardPoints = 50; // XP reward for completion
    
    @Column(length = 50)
    @Builder.Default
    private String difficulty = "medium"; // easy, medium, hard
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public enum ChallengeType {
        COMPLETE_LESSONS("Complete X lessons"),
        EARN_POINTS("Earn X points today"),
        PERFECT_EXERCISES("Get X exercises perfect"),
        STUDY_MINUTES("Study for X minutes"),
        MAINTAIN_STREAK("Don't break your streak"),
        LISTENING_PRACTICE("Complete X listening exercises"),
        SPEAKING_PRACTICE("Complete X speaking exercises"),
        STORY_READING("Read X stories"),
        ACCURACY_CHALLENGE("Maintain X% accuracy"),
        SPEED_CHALLENGE("Complete lesson in X minutes"),
        VOCABULARY_BOOST("Learn X new words"),
        PRONUNCIATION_PRACTICE("Practice pronunciation X times");
        
        private final String description;
        
        ChallengeType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
