package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.OfflineContent;
import com.example.Brainio.entity.OfflineContent.ContentType;
import com.example.Brainio.entity.OfflineContent.DownloadStatus;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.OfflineContentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OfflineModeService {
    
    private final OfflineContentRepository offlineContentRepository;
    
    // ========== CONTENT DOWNLOAD MANAGEMENT ==========
    
    @Transactional
    public OfflineContent requestDownload(User user, ContentType contentType, Long contentId, 
                                        String title, String description, Integer priority) {
        // Check if content already exists
        if (offlineContentRepository.existsByUserAndContentTypeAndContentId(user, contentType, contentId)) {
            throw new IllegalStateException("Content already queued for download");
        }
        
        OfflineContent offlineContent = OfflineContent.builder()
            .user(user)
            .contentType(contentType)
            .contentId(contentId)
            .title(title)
            .description(description)
            .priority(priority != null ? priority : 5)
            .expiresAt(LocalDateTime.now().plusDays(30)) // Default 30-day expiry
            .build();
        
        // Estimate content size based on type
        offlineContent.setSizeBytes(estimateContentSize(contentType));
        
        OfflineContent saved = offlineContentRepository.save(offlineContent);
        log.info("Queued {} for offline download: {}", contentType, title);
        
        // Start download process (in real implementation, this would be async)
        processDownload(saved);
        
        return saved;
    }
    
    @Transactional
    public void processDownload(OfflineContent content) {
        try {
            content.setStatus(DownloadStatus.DOWNLOADING);
            offlineContentRepository.save(content);
            
            // Simulate content preparation (in real implementation, this would fetch and package content)
            String contentData = prepareOfflineContent(content);
            content.setContentData(contentData);
            
            // Mark as completed
            content.markAsDownloaded();
            offlineContentRepository.save(content);
            
            log.info("Successfully downloaded offline content: {}", content.getTitle());
            
        } catch (Exception e) {
            content.setStatus(DownloadStatus.FAILED);
            offlineContentRepository.save(content);
            log.error("Failed to download offline content: {}", content.getTitle(), e);
        }
    }
    
    @Transactional
    public void cancelDownload(Long contentId) {
        offlineContentRepository.findById(contentId).ifPresent(content -> {
            if (content.getStatus() == DownloadStatus.DOWNLOADING || 
                content.getStatus() == DownloadStatus.PENDING) {
                content.setStatus(DownloadStatus.CANCELLED);
                offlineContentRepository.save(content);
                log.info("Cancelled download for: {}", content.getTitle());
            }
        });
    }
    
    @Transactional
    public void retryFailedDownload(Long contentId) {
        offlineContentRepository.findById(contentId).ifPresent(content -> {
            if (content.getStatus() == DownloadStatus.FAILED) {
                content.setStatus(DownloadStatus.PENDING);
                offlineContentRepository.save(content);
                processDownload(content);
            }
        });
    }
    
    // ========== CONTENT ACCESS ==========
    
    public List<OfflineContent> getUserOfflineContent(User user) {
        return offlineContentRepository.findByUserAndIsAvailableOfflineTrueOrderByLastAccessedAtDesc(user);
    }
    
    public List<OfflineContent> getUserContentByType(User user, ContentType contentType) {
        return offlineContentRepository.findByUserAndContentTypeOrderByCreatedAtDesc(user, contentType);
    }
    
    public Optional<OfflineContent> getOfflineContent(User user, ContentType contentType, Long contentId) {
        Optional<OfflineContent> content = offlineContentRepository
            .findByUserAndContentTypeAndContentId(user, contentType, contentId);
        
        // Mark as accessed if found
        content.ifPresent(c -> {
            if (c.isDownloaded()) {
                c.markAsAccessed();
                offlineContentRepository.save(c);
            }
        });
        
        return content;
    }
    
    public List<OfflineContent> getPendingDownloads(User user) {
        List<DownloadStatus> pendingStatuses = List.of(
            DownloadStatus.PENDING, 
            DownloadStatus.DOWNLOADING, 
            DownloadStatus.PAUSED
        );
        return offlineContentRepository.findByUserAndStatusInOrderByPriorityAsc(user, pendingStatuses);
    }
    
    // ========== AUTO-DOWNLOAD FEATURES ==========
    
    @Transactional
    public void enableAutoDownload(User user, ContentType contentType, boolean enabled) {
        // This would configure auto-download preferences
        // In a real implementation, this would update user preferences
        log.info("Auto-download for {} set to {} for user {}", 
                contentType, enabled, user.getUsername());
    }
    
    @Transactional
    public void processAutoDownloads(User user) {
        List<OfflineContent> autoDownloadContent = offlineContentRepository
            .findByUserAndIsAutoDownloadTrueAndStatusNot(user, DownloadStatus.COMPLETED);
        
        for (OfflineContent content : autoDownloadContent) {
            if (content.isReadyForDownload()) {
                processDownload(content);
            }
        }
    }
    
    // ========== STORAGE MANAGEMENT ==========
    
    public Map<String, Object> getStorageInfo(User user) {
        Map<String, Object> storageInfo = new HashMap<>();
        
        Long totalSize = offlineContentRepository.getTotalSizeForUser(user);
        List<Object[]> contentCounts = offlineContentRepository.countContentByType(user);
        
        storageInfo.put("totalSizeBytes", totalSize);
        storageInfo.put("formattedSize", formatSize(totalSize));
        
        Map<String, Integer> contentByType = new HashMap<>();
        for (Object[] count : contentCounts) {
            ContentType type = (ContentType) count[0];
            Long countValue = (Long) count[1];
            contentByType.put(type.getDisplayName(), countValue.intValue());
        }
        storageInfo.put("contentByType", contentByType);
        
        return storageInfo;
    }
    
    @Transactional
    public void cleanupUnusedContent(User user, int unusedDays) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(unusedDays);
        List<OfflineContent> unusedContent = offlineContentRepository
            .findUnusedContent(user, threshold);
        
        for (OfflineContent content : unusedContent) {
            deleteOfflineContent(content.getId());
        }
        
        log.info("Cleaned up {} unused offline content items for user {}", 
                unusedContent.size(), user.getUsername());
    }
    
    @Transactional
    public void deleteOfflineContent(Long contentId) {
        offlineContentRepository.findById(contentId).ifPresent(content -> {
            content.setIsAvailableOffline(false);
            content.setStatus(DownloadStatus.CANCELLED);
            content.setContentData(null); // Clear content data to save space
            offlineContentRepository.save(content);
        });
    }
    
    // ========== CONTENT PREPARATION ==========
    
    private String prepareOfflineContent(OfflineContent content) {
        // This would prepare content for offline use based on content type
        return switch (content.getContentType()) {
            case LESSON -> prepareLessonContent(content);
            case EXERCISE -> prepareExerciseContent(content);
            case STORY -> prepareStoryContent(content);
            case AUDIO -> prepareAudioContent(content);
            case VOCABULARY -> prepareVocabularyContent(content);
            case GRAMMAR_GUIDE -> prepareGrammarContent(content);
            case COURSE_PACK -> prepareCoursePackContent(content);
            case DAILY_CHALLENGE -> prepareDailyChallengeContent(content);
            case ACHIEVEMENT_DATA -> prepareAchievementContent(content);
            case USER_PROGRESS -> prepareUserProgressContent(content);
        };
    }
    
    private String prepareLessonContent(OfflineContent content) {
        // In real implementation, would fetch lesson data, exercises, and resources
        return """
            {
                "type": "lesson",
                "id": %d,
                "title": "%s",
                "content": "Offline lesson content prepared",
                "exercises": [],
                "resources": [],
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareExerciseContent(OfflineContent content) {
        return """
            {
                "type": "exercise",
                "id": %d,
                "title": "%s",
                "questions": [],
                "answers": [],
                "explanations": [],
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareStoryContent(OfflineContent content) {
        return """
            {
                "type": "story",
                "id": %d,
                "title": "%s",
                "content": "Story content for offline reading",
                "audioUrls": [],
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareAudioContent(OfflineContent content) {
        return """
            {
                "type": "audio",
                "id": %d,
                "title": "%s",
                "audioData": "base64_encoded_audio_data",
                "transcript": "Audio transcript",
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareVocabularyContent(OfflineContent content) {
        return """
            {
                "type": "vocabulary",
                "id": %d,
                "title": "%s",
                "words": [],
                "definitions": [],
                "examples": [],
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareGrammarContent(OfflineContent content) {
        return """
            {
                "type": "grammar",
                "id": %d,
                "title": "%s",
                "rules": [],
                "examples": [],
                "exercises": [],
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareCoursePackContent(OfflineContent content) {
        return """
            {
                "type": "course_pack",
                "id": %d,
                "title": "%s",
                "lessons": [],
                "exercises": [],
                "resources": [],
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareDailyChallengeContent(OfflineContent content) {
        return """
            {
                "type": "daily_challenge",
                "id": %d,
                "title": "%s",
                "challenge": "Challenge content",
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareAchievementContent(OfflineContent content) {
        return """
            {
                "type": "achievement",
                "id": %d,
                "title": "%s",
                "progress": {},
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    private String prepareUserProgressContent(OfflineContent content) {
        return """
            {
                "type": "user_progress",
                "id": %d,
                "title": "%s",
                "progressData": {},
                "timestamp": "%s"
            }
            """.formatted(content.getContentId(), content.getTitle(), LocalDateTime.now());
    }
    
    // ========== UTILITY METHODS ==========
    
    private Long estimateContentSize(ContentType contentType) {
        // Estimate content size in bytes based on content type
        return switch (contentType) {
            case LESSON -> 500_000L; // 500KB
            case EXERCISE -> 100_000L; // 100KB
            case STORY -> 200_000L; // 200KB
            case AUDIO -> 2_000_000L; // 2MB
            case VOCABULARY -> 50_000L; // 50KB
            case GRAMMAR_GUIDE -> 300_000L; // 300KB
            case COURSE_PACK -> 5_000_000L; // 5MB
            case DAILY_CHALLENGE -> 150_000L; // 150KB
            case ACHIEVEMENT_DATA -> 10_000L; // 10KB
            case USER_PROGRESS -> 20_000L; // 20KB
        };
    }
    
    private String formatSize(Long sizeBytes) {
        if (sizeBytes == 0) return "0 B";
        if (sizeBytes < 1024) return sizeBytes + " B";
        if (sizeBytes < 1024 * 1024) return String.format("%.1f KB", sizeBytes / 1024.0);
        if (sizeBytes < 1024 * 1024 * 1024) return String.format("%.1f MB", sizeBytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", sizeBytes / (1024.0 * 1024.0 * 1024.0));
    }
    
    // ========== SCHEDULED MAINTENANCE ==========
    
    @Transactional
    public void performMaintenanceTasks() {
        // Mark expired content
        offlineContentRepository.markExpiredContent(LocalDateTime.now());
        
        // Clean up old failed downloads
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        offlineContentRepository.cleanupOldFailedContent(cutoffDate);
        
        log.info("Performed offline content maintenance tasks");
    }
    
    public Map<String, Object> getDownloadStatistics(User user) {
        List<Object[]> stats = offlineContentRepository.getDownloadStatistics(user);
        Map<String, Object> statistics = new HashMap<>();
        
        for (Object[] stat : stats) {
            DownloadStatus status = (DownloadStatus) stat[0];
            Long count = (Long) stat[1];
            Long totalSize = (Long) stat[2];
            
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("count", count);
            statusInfo.put("totalSize", totalSize);
            statusInfo.put("formattedSize", formatSize(totalSize));
            
            statistics.put(status.getDisplayName(), statusInfo);
        }
        
        return statistics;
    }
}
