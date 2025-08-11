package com.example.Brainio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "speech_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpeechResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;
    
    @Column(length = 500)
    private String recordedAudioUrl; // URL to user's recorded audio
    
    @Column(columnDefinition = "TEXT")
    private String transcribedText; // What speech-to-text detected
    
    @Column(precision = 5)
    private Double accuracyScore; // 0.00 to 100.00
    
    @Column(precision = 5)
    private Double pronunciationScore; // 0.00 to 100.00
    
    @Column(precision = 5)
    private Double fluencyScore; // 0.00 to 100.00
    
    @Column(columnDefinition = "TEXT")
    private String feedback; // Detailed feedback for improvement
    
    @Column(columnDefinition = "TEXT")
    private String detailedAnalysis; // JSON with word-by-word analysis
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime recordedAt = LocalDateTime.now();
    
    // Helper method to calculate overall score
    public Double getOverallScore() {
        if (accuracyScore == null || pronunciationScore == null || fluencyScore == null) {
            return 0.0;
        }
        return (accuracyScore + pronunciationScore + fluencyScore) / 3.0;
    }
}
