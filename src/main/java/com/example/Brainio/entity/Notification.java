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
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // User who receives the notification
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender; // User who triggered the notification (optional)
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    
    @Column(columnDefinition = "TEXT")
    private String actionUrl; // URL to navigate when clicked
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON metadata for additional info
    
    // Related entities for context
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id")
    private Achievement relatedAchievement;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friendship_id")
    private Friendship relatedFriendship;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    private Club relatedClub;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id")
    private League relatedLeague;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private NotificationPriority priority = NotificationPriority.NORMAL;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isRead = false;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActionable = false; // Requires user action (accept/decline)
    
    private LocalDateTime readAt;
    
    private LocalDateTime expiresAt; // Optional expiration date
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public enum NotificationType {
        // Achievement notifications
        ACHIEVEMENT_UNLOCKED("Achievement Unlocked!"),
        LEVEL_UP("Level Up!"),
        STREAK_MILESTONE("Streak Milestone!"),
        
        // Social notifications
        FRIEND_REQUEST("Friend Request"),
        FRIEND_ACCEPTED("Friend Request Accepted"),
        FRIEND_ACTIVITY("Friend Activity"),
        
        // Club notifications
        CLUB_INVITATION("Club Invitation"),
        CLUB_REQUEST("Club Join Request"),
        CLUB_CHALLENGE("Club Challenge"),
        CLUB_GOAL_REACHED("Club Goal Reached"),
        CLUB_PROMOTION("Club Role Change"),
        
        // League notifications
        LEAGUE_PROMOTION("League Promotion"),
        LEAGUE_RELEGATION("League Relegation"),
        LEAGUE_WEEK_END("League Week Ending"),
        LEAGUE_POSITION("League Position Update"),
        
        // Challenge notifications
        DAILY_CHALLENGE("Daily Challenge"),
        CHALLENGE_REMINDER("Challenge Reminder"),
        CHALLENGE_COMPLETED("Challenge Completed"),
        
        // Learning notifications
        LESSON_AVAILABLE("New Lesson Available"),
        COURSE_COMPLETED("Course Completed"),
        STUDY_REMINDER("Study Reminder"),
        COMEBACK_REMINDER("We Miss You!"),
        
        // System notifications
        SYSTEM_UPDATE("System Update"),
        MAINTENANCE("Maintenance Notice"),
        FEATURE_ANNOUNCEMENT("New Feature");
        
        private final String defaultTitle;
        
        NotificationType(String defaultTitle) {
            this.defaultTitle = defaultTitle;
        }
        
        public String getDefaultTitle() {
            return defaultTitle;
        }
    }
    
    public enum NotificationPriority {
        LOW,        // Can be delayed, batched
        NORMAL,     // Standard notification
        HIGH,       // Important, show prominently
        URGENT      // Critical, show immediately
    }
    
    // Helper methods
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean canBeRead() {
        return !isExpired();
    }
    
    public void markAsRead() {
        if (canBeRead()) {
            this.isRead = true;
            this.readAt = LocalDateTime.now();
        }
    }
    
    public void markAsUnread() {
        this.isRead = false;
        this.readAt = null;
    }
    
    public boolean requiresAction() {
        return isActionable && !isRead && !isExpired();
    }
    
    public long getHoursSinceCreated() {
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toHours();
    }
    
    public long getDaysUntilExpiry() {
        if (expiresAt == null) return Long.MAX_VALUE;
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).toDays();
    }
    
    public boolean isRecent() {
        return getHoursSinceCreated() <= 24; // Last 24 hours
    }
    
    public String getTimeAgo() {
        long hours = getHoursSinceCreated();
        if (hours < 1) return "Just now";
        if (hours < 24) return hours + "h ago";
        long days = hours / 24;
        if (days < 7) return days + "d ago";
        long weeks = days / 7;
        return weeks + "w ago";
    }
}
