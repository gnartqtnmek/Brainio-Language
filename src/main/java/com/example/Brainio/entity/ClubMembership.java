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
@Table(name = "club_memberships", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"club_id", "user_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClubMembership {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MemberRole role = MemberRole.MEMBER;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MembershipStatus status = MembershipStatus.ACTIVE;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer weeklyContribution = 0; // XP contributed this week
    
    @Column(nullable = false)
    @Builder.Default
    private Integer totalContribution = 0; // Total XP contributed to club
    
    @Column(nullable = false)
    @Builder.Default
    private Integer rank = 1; // Rank within the club (1 = highest contributor)
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime joinedAt = LocalDateTime.now();
    
    private LocalDateTime leftAt;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime lastActiveAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(columnDefinition = "TEXT")
    private String joinMessage; // Message when joining/requesting
    
    public enum MemberRole {
        CREATOR,    // Club creator (cannot be removed)
        ADMIN,      // Club administrator
        MODERATOR,  // Can manage some club activities
        MEMBER      // Regular member
    }
    
    public enum MembershipStatus {
        ACTIVE,     // Active member
        PENDING,    // Requested to join (for private clubs)
        BANNED,     // Banned from club
        LEFT        // Left the club
    }
    
    // Helper methods
    public boolean isActive() {
        return status == MembershipStatus.ACTIVE;
    }
    
    public boolean isPending() {
        return status == MembershipStatus.PENDING;
    }
    
    public boolean canManageClub() {
        return role == MemberRole.CREATOR || role == MemberRole.ADMIN;
    }
    
    public boolean canModerate() {
        return role == MemberRole.CREATOR || role == MemberRole.ADMIN || role == MemberRole.MODERATOR;
    }
    
    public void leave() {
        this.status = MembershipStatus.LEFT;
        this.leftAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void ban() {
        this.status = MembershipStatus.BANNED;
        this.leftAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void activate() {
        this.status = MembershipStatus.ACTIVE;
        this.leftAt = null;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addContribution(Integer points) {
        this.weeklyContribution += points;
        this.totalContribution += points;
        this.lastActiveAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void resetWeeklyContribution() {
        this.weeklyContribution = 0;
        this.updatedAt = LocalDateTime.now();
    }
}
