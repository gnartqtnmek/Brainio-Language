package com.example.Brainio.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "placement_tests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementTest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(length = 500)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TestType testType = TestType.COMPREHENSIVE;
    
    @Column
    @Builder.Default
    private Integer estimatedMinutes = 15;
    
    @Column
    @Builder.Default
    private Integer totalQuestions = 20;
    
    @Column
    @Builder.Default
    private Boolean isActive = true;
    
    @Column
    @Builder.Default
    private Integer difficultyLevel = 1; // 1-5
    
    @Column(columnDefinition = "TEXT")
    private String instructions; // JSON with test instructions
    
    @Column(columnDefinition = "TEXT")  
    private String scoringRubric; // JSON with scoring criteria
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "placementTest", cascade = CascadeType.ALL)
    private List<PlacementTestResult> results;
    
    // Test Types
    public enum TestType {
        COMPREHENSIVE("Comprehensive Test", "Tests all language skills"),
        VOCABULARY("Vocabulary Test", "Tests word knowledge"),
        GRAMMAR("Grammar Test", "Tests grammar understanding"),
        LISTENING("Listening Test", "Tests audio comprehension"),
        SPEAKING("Speaking Test", "Tests pronunciation and speaking"),
        READING("Reading Test", "Tests reading comprehension"),
        WRITING("Writing Test", "Tests writing skills"),
        ADAPTIVE("Adaptive Test", "Adjusts difficulty based on responses"),
        QUICK("Quick Assessment", "Brief skill assessment");
        
        private final String displayName;
        private final String description;
        
        TestType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Helper methods
    public boolean isQuickTest() {
        return testType == TestType.QUICK || estimatedMinutes <= 10;
    }
    
    public boolean isAdaptive() {
        return testType == TestType.ADAPTIVE;
    }
    
    public String getDifficultyLabel() {
        return switch (difficultyLevel) {
            case 1 -> "Beginner";
            case 2 -> "Elementary";
            case 3 -> "Intermediate";
            case 4 -> "Upper-Intermediate";
            case 5 -> "Advanced";
            default -> "Unknown";
        };
    }
}
