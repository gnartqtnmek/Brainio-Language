package com.example.Brainio.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "skill_assessments", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "skill_type", "language_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillAssessment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "skill_type", nullable = false)
    private SkillType skillType;
    
    @ManyToOne
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;
    
    @Column(precision = 3)
    @Builder.Default
    private Double proficiencyScore = 0.0; // 0.0 - 1.0
    
    @Column(precision = 3)
    @Builder.Default
    private Double confidence = 0.0; // Confidence in the assessment
    
    @Column
    @Builder.Default
    private Integer assessmentCount = 1;
    
    @Column
    @Builder.Default
    private Integer correctAnswers = 0;
    
    @Column
    @Builder.Default
    private Integer totalAnswers = 0;
    
    @Column
    private String strongAreas; // JSON array of strong sub-skills
    
    @Column
    private String weakAreas; // JSON array of weak sub-skills
    
    @Column
    private String recommendations; // JSON array of recommendations
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "last_assessed_at")
    private LocalDateTime lastAssessedAt;
    
    // Skill Types
    public enum SkillType {
        VOCABULARY("Vocabulary", "Word knowledge and usage"),
        GRAMMAR("Grammar", "Sentence structure and rules"),
        LISTENING("Listening", "Audio comprehension"),
        SPEAKING("Speaking", "Pronunciation and fluency"),
        READING("Reading", "Text comprehension"),
        WRITING("Writing", "Text composition"),
        TRANSLATION("Translation", "Language conversion"),
        CONVERSATION("Conversation", "Interactive communication");
        
        private final String displayName;
        private final String description;
        
        SkillType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Helper methods
    public void updateScore(boolean correct) {
        totalAnswers++;
        if (correct) {
            correctAnswers++;
        }
        
        // Recalculate proficiency score with weighted average
        double newScore = (double) correctAnswers / totalAnswers;
        this.proficiencyScore = (this.proficiencyScore * 0.7) + (newScore * 0.3);
        
        // Update confidence based on assessment count
        this.confidence = Math.min(1.0, assessmentCount / 10.0);
        this.lastAssessedAt = LocalDateTime.now();
    }
    
    public void recordAssessment(double score) {
        assessmentCount++;
        this.proficiencyScore = (this.proficiencyScore * 0.8) + (score * 0.2);
        this.confidence = Math.min(1.0, assessmentCount / 10.0);
        this.lastAssessedAt = LocalDateTime.now();
    }
    
    public String getProficiencyLevel() {
        if (proficiencyScore >= 0.9) return "Expert";
        if (proficiencyScore >= 0.7) return "Advanced";
        if (proficiencyScore >= 0.5) return "Intermediate";
        if (proficiencyScore >= 0.3) return "Beginner";
        return "Novice";
    }
    
    public boolean needsImprovement() {
        return proficiencyScore < 0.6;
    }
    
    public boolean isStrongSkill() {
        return proficiencyScore >= 0.8 && confidence >= 0.7;
    }
}
