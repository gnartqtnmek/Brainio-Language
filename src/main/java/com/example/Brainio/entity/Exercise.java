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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "exercises")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Exercise {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String question;
    
    private String instruction;
    private String image;
    private Integer orderNumber;
    
    @Enumerated(EnumType.STRING)
    private ExerciseType type;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;
    
    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ExerciseOption> options;
    
    // Audio support fields
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "audio_id")
    private Audio audio;
    
    private Boolean hasAudio = false;
    private Boolean requiresSpeaking = false;
    
    private String correctAnswer;
    private String explanation;
    private Integer points = 10;
    private Boolean isActive = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum ExerciseType {
        // Original types
        MULTIPLE_CHOICE, TRUE_FALSE, FILL_BLANK, MATCHING, TRANSLATION,
        
        // New Duolingo-style types
        LISTENING,              // Listen and type what you hear
        SPEAKING,               // Record pronunciation 
        SENTENCE_BUILDING,      // Arrange words to form sentence
        IMAGE_MATCHING,         // Match image to word
        CONVERSATION,           // Interactive dialogue
        STORY_COMPREHENSION,    // Answer questions about story
        PRONUNCIATION_PRACTICE  // Repeat after audio
    }
} 