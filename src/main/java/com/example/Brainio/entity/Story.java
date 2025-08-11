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
@Table(name = "stories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Story {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer difficulty = 1; // 1-5 (beginner to advanced)
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content; // JSON containing story slides and interactions
    
    @Column(length = 500)
    private String coverImageUrl;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer estimatedMinutes = 5; // Reading time estimate
    
    @Column(nullable = false)
    @Builder.Default
    private Integer totalSlides = 1; // Total number of story slides
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StoryType type = StoryType.INTERACTIVE;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // Relationships
    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StoryProgress> progressList;
    
    public enum StoryType {
        INTERACTIVE,    // Stories with questions and interactions
        NARRATIVE,      // Pure reading stories
        DIALOGUE,       // Conversation-based stories
        AUDIO_STORY,    // Stories with audio narration
        VISUAL_STORY    // Stories with rich visuals
    }
    
    // Helper method to calculate completion rate
    public Double getCompletionRate() {
        if (progressList == null || progressList.isEmpty()) return 0.0;
        
        long completedCount = progressList.stream()
                .mapToLong(p -> p.getCompleted() ? 1 : 0)
                .sum();
        
        return (double) completedCount / progressList.size() * 100.0;
    }
}
