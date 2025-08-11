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
@Table(name = "friendships", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "friend_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Friendship {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // The user who initiated the friendship
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friend_id", nullable = false)
    private User friend; // The friend user
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private FriendshipStatus status = FriendshipStatus.PENDING;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    private LocalDateTime acceptedAt;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(columnDefinition = "TEXT")
    private String message; // Optional message when sending friend request
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isBlocked = false; // If one user blocked the other
    
    public enum FriendshipStatus {
        PENDING,    // Friend request sent, waiting for acceptance
        ACCEPTED,   // Friend request accepted, they are friends
        DECLINED,   // Friend request declined
        BLOCKED     // One user blocked the other
    }
    
    // Helper methods
    public void accept() {
        this.status = FriendshipStatus.ACCEPTED;
        this.acceptedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void decline() {
        this.status = FriendshipStatus.DECLINED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void block() {
        this.status = FriendshipStatus.BLOCKED;
        this.isBlocked = true;
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isActive() {
        return status == FriendshipStatus.ACCEPTED;
    }
    
    public boolean isPending() {
        return status == FriendshipStatus.PENDING;
    }
}
