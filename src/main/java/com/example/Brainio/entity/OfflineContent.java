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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "offline_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfflineContent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentType contentType;
    
    @Column(name = "content_id", nullable = false)
    private Long contentId; // ID of the actual content (lesson, exercise, story, etc.)
    
    @Column(nullable = false, length = 300)
    private String title;
    
    @Column(length = 1000)
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String contentData; // JSON containing the offline content
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON with additional metadata
    
    @Column
    @Builder.Default
    private Long sizeBytes = 0L; // Size of content in bytes
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DownloadStatus status = DownloadStatus.PENDING;
    
    @Column
    @Builder.Default
    private Integer priority = 5; // 1 (highest) - 10 (lowest)
    
    @Column
    @Builder.Default
    private Boolean isAutoDownload = false; // Automatically downloaded content
    
    @Column
    @Builder.Default
    private Boolean isAvailableOffline = false;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt; // When offline access expires
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "downloaded_at")
    private LocalDateTime downloadedAt;
    
    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;
    
    // Content Types
    public enum ContentType {
        LESSON("Lesson", "Complete lesson content"),
        EXERCISE("Exercise", "Interactive exercise"),
        STORY("Story", "Reading story content"),
        AUDIO("Audio", "Audio pronunciation guide"),
        VOCABULARY("Vocabulary", "Vocabulary lists and definitions"),
        GRAMMAR_GUIDE("Grammar Guide", "Grammar explanations and rules"),
        COURSE_PACK("Course Pack", "Complete course package"),
        DAILY_CHALLENGE("Daily Challenge", "Daily challenge content"),
        ACHIEVEMENT_DATA("Achievement Data", "Achievement progress data"),
        USER_PROGRESS("User Progress", "User progress and statistics");
        
        private final String displayName;
        private final String description;
        
        ContentType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Download Status
    public enum DownloadStatus {
        PENDING("Pending", "Waiting to be downloaded"),
        DOWNLOADING("Downloading", "Currently downloading"),
        COMPLETED("Completed", "Download completed successfully"),
        FAILED("Failed", "Download failed"),
        PAUSED("Paused", "Download paused by user"),
        EXPIRED("Expired", "Content expired and needs refresh"),
        CANCELLED("Cancelled", "Download cancelled by user");
        
        private final String displayName;
        private final String description;
        
        DownloadStatus(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    // Helper methods
    public void markAsDownloaded() {
        this.status = DownloadStatus.COMPLETED;
        this.downloadedAt = LocalDateTime.now();
        this.isAvailableOffline = true;
    }
    
    public void markAsAccessed() {
        this.lastAccessedAt = LocalDateTime.now();
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isReadyForDownload() {
        return status == DownloadStatus.PENDING || status == DownloadStatus.FAILED;
    }
    
    public boolean isDownloaded() {
        return status == DownloadStatus.COMPLETED && isAvailableOffline;
    }
    
    public String getFormattedSize() {
        if (sizeBytes == 0) return "Unknown";
        if (sizeBytes < 1024) return sizeBytes + " B";
        if (sizeBytes < 1024 * 1024) return String.format("%.1f KB", sizeBytes / 1024.0);
        return String.format("%.1f MB", sizeBytes / (1024.0 * 1024.0));
    }
    
    public int getDaysUntilExpiry() {
        if (expiresAt == null) return -1; // Never expires
        return (int) java.time.Duration.between(LocalDateTime.now(), expiresAt).toDays();
    }
    
    public boolean needsRefresh() {
        return isExpired() || 
               (downloadedAt != null && downloadedAt.isBefore(LocalDateTime.now().minusDays(7)));
    }
}
