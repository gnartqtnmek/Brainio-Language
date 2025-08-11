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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActivity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType type;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description; // Human-readable description of the activity
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON metadata for additional info
    
    // Related entities for context
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id")
    private Lesson relatedLesson;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id")
    private Achievement relatedAchievement;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id")
    private Story relatedStory;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer pointsEarned = 0; // Points earned from this activity
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isVisible = true; // Whether this activity should appear in feeds
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public enum ActivityType {
        // Learning activities
        LESSON_COMPLETED("completed a lesson"),
        EXERCISE_PERFECT("got perfect score on exercise"),
        STORY_FINISHED("finished reading a story"),
        STREAK_MILESTONE("reached streak milestone"),
        
        // Achievement activities
        ACHIEVEMENT_UNLOCKED("unlocked an achievement"),
        LEVEL_UP("leveled up"),
        BADGE_EARNED("earned a badge"),
        
        // Social activities
        FRIEND_ADDED("made a new friend"),
        CLUB_JOINED("joined a club"),
        CLUB_CREATED("created a club"),
        CHALLENGE_WON("won a challenge"),
        
        // Challenge activities
        DAILY_CHALLENGE_COMPLETED("completed daily challenge"),
        WEEKLY_CHALLENGE_WON("won weekly challenge"),
        LEAGUE_PROMOTED("promoted to higher league"),
        
        // Language activities
        LANGUAGE_STARTED("started learning new language"),
        COURSE_COMPLETED("completed a course"),
        PRONUNCIATION_IMPROVED("improved pronunciation"),
        
        // Special activities
        COMEBACK("returned after absence"),
        PERFECT_WEEK("had a perfect week"),
        TOP_LEARNER("became top learner");
        
        private final String description;
        
        ActivityType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // Helper method to generate activity description
    public String generateDescription() {
        return switch (type) {
            case LESSON_COMPLETED -> String.format("%s completed \"%s\"", 
                user.getFirstName(), 
                relatedLesson != null ? relatedLesson.getTitle() : "a lesson");
            case ACHIEVEMENT_UNLOCKED -> String.format("%s unlocked \"%s\"",
                user.getFirstName(),
                relatedAchievement != null ? relatedAchievement.getName() : "an achievement");
            case STORY_FINISHED -> String.format("%s finished reading \"%s\"",
                user.getFirstName(),
                relatedStory != null ? relatedStory.getTitle() : "a story");
            case STREAK_MILESTONE -> String.format("%s reached a %d-day streak!",
                user.getFirstName(), user.getCurrentStreak());
            default -> String.format("%s %s", user.getFirstName(), type.getDescription());
        };
    }
}
