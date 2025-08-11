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
@Table(name = "audios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audio {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 500)
    private String audioUrl;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String text; // The text content of the audio
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id")
    private Language language;
    
    @Enumerated(EnumType.STRING)
    private AudioType type;
    
    @Column(nullable = false)
    private Integer duration; // Duration in seconds
    
    @Column(length = 100)
    private String speaker; // Voice type: "male", "female", "native_male", etc.
    
    @Column(columnDefinition = "TEXT")
    private String phonetics; // Phonetic transcription for pronunciation
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public enum AudioType {
        WORD_PRONUNCIATION,    // Single word pronunciation
        SENTENCE_PRONUNCIATION, // Full sentence pronunciation
        LISTENING_EXERCISE,    // Audio for listening comprehension
        CONVERSATION_SNIPPET,  // Dialogue audio
        STORY_NARRATION       // Story reading audio
    }
}
