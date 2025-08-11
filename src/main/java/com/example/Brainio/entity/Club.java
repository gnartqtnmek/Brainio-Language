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
@Table(name = "clubs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Club {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator; // User who created the club
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id")
    private Language language; // Optional: club focused on specific language
    
    @Column(length = 500)
    private String iconUrl;
    
    @Column(length = 500)
    private String bannerUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ClubType type = ClubType.STUDY_GROUP;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ClubPrivacy privacy = ClubPrivacy.PUBLIC;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer maxMembers = 50; // Maximum number of members
    
    @Column(nullable = false)
    @Builder.Default
    private Integer memberCount = 1; // Current number of members (including creator)
    
    @Column(nullable = false)
    @Builder.Default
    private Integer totalPoints = 0; // Total points earned by all members
    
    @Column(nullable = false)
    @Builder.Default
    private Integer weeklyGoal = 1000; // Weekly XP goal for the club
    
    @Column(nullable = false)
    @Builder.Default
    private Integer currentWeeklyPoints = 0; // Points earned this week
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // Relationships
    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ClubMembership> memberships;
    
    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ClubChallenge> challenges;
    
    public enum ClubType {
        STUDY_GROUP("Study Group"),
        LANGUAGE_SPECIFIC("Language Focus"),
        BEGINNER_FRIENDLY("Beginner Friendly"),
        ADVANCED_LEARNERS("Advanced Learners"),
        COMPETITIVE("Competitive"),
        CASUAL("Casual Learning"),
        REGIONAL("Regional/Local"),
        PROFESSIONAL("Professional Development");
        
        private final String displayName;
        
        ClubType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum ClubPrivacy {
        PUBLIC,     // Anyone can join
        PRIVATE,    // Invitation only
        REQUEST     // Anyone can request to join
    }
    
    // Helper methods
    public boolean isFull() {
        return memberCount >= maxMembers;
    }
    
    public boolean hasWeeklyGoalMet() {
        return currentWeeklyPoints >= weeklyGoal;
    }
    
    public Double getWeeklyProgress() {
        if (weeklyGoal == 0) return 100.0;
        return Math.min(100.0, (currentWeeklyPoints.doubleValue() / weeklyGoal) * 100);
    }
    
    public void incrementMemberCount() {
        this.memberCount++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void decrementMemberCount() {
        this.memberCount = Math.max(0, this.memberCount - 1);
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addWeeklyPoints(Integer points) {
        this.currentWeeklyPoints += points;
        this.totalPoints += points;
        this.updatedAt = LocalDateTime.now();
    }
}
