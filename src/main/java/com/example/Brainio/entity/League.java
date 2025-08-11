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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "leagues")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class League {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeagueTier tier;
    
    @Column(length = 500)
    private String iconUrl;
    
    @Column(length = 50)
    private String colorCode; // Hex color for the league
    
    @Column(nullable = false)
    private Integer minPoints; // Minimum points to enter this league
    
    @Column(nullable = false)
    private Integer maxMembers; // Maximum members per league instance
    
    @Column(nullable = false)
    @Builder.Default
    private Integer promotionCount = 10; // Top N users get promoted
    
    @Column(nullable = false)
    @Builder.Default
    private Integer relegationCount = 5; // Bottom N users get demoted
    
    @Column(nullable = false)
    @Builder.Default
    private Integer weekDuration = 7; // League duration in days
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "league", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LeagueParticipation> participations;
    
    public enum LeagueTier {
        BRONZE("Bronze League", 0, "#CD7F32"),
        SILVER("Silver League", 1000, "#C0C0C0"),
        GOLD("Gold League", 5000, "#FFD700"),
        SAPPHIRE("Sapphire League", 15000, "#0F52BA"),
        RUBY("Ruby League", 30000, "#E0115F"),
        EMERALD("Emerald League", 50000, "#50C878"),
        AMETHYST("Amethyst League", 75000, "#9966CC"),
        PEARL("Pearl League", 100000, "#F8F6FF"),
        OBSIDIAN("Obsidian League", 150000, "#3C3C3C"),
        DIAMOND("Diamond League", 250000, "#B9F2FF");
        
        private final String displayName;
        private final int minPoints;
        private final String colorCode;
        
        LeagueTier(String displayName, int minPoints, String colorCode) {
            this.displayName = displayName;
            this.minPoints = minPoints;
            this.colorCode = colorCode;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public int getMinPoints() {
            return minPoints;
        }
        
        public String getColorCode() {
            return colorCode;
        }
        
        public LeagueTier getNextTier() {
            LeagueTier[] values = LeagueTier.values();
            int currentIndex = this.ordinal();
            return currentIndex < values.length - 1 ? values[currentIndex + 1] : this;
        }
        
        public LeagueTier getPreviousTier() {
            LeagueTier[] values = LeagueTier.values();
            int currentIndex = this.ordinal();
            return currentIndex > 0 ? values[currentIndex - 1] : this;
        }
    }
    
    // Helper methods
    public boolean canPromote() {
        return tier != LeagueTier.DIAMOND; // Diamond is the highest
    }
    
    public boolean canRelegate() {
        return tier != LeagueTier.BRONZE; // Bronze is the lowest
    }
    
    public League getPromotionLeague() {
        if (!canPromote()) return null;
        return League.builder()
                .tier(tier.getNextTier())
                .build();
    }
    
    public League getRelegationLeague() {
        if (!canRelegate()) return null;
        return League.builder()
                .tier(tier.getPreviousTier())
                .build();
    }
}
