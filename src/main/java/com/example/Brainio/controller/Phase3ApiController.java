package com.example.Brainio.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Brainio.entity.AITutorSession;
import com.example.Brainio.entity.AITutorSession.SessionType;
import com.example.Brainio.entity.AdaptiveRecommendation;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.LearningPath;
import com.example.Brainio.entity.OfflineContent;
import com.example.Brainio.entity.OfflineContent.ContentType;
import com.example.Brainio.entity.PlacementTest;
import com.example.Brainio.entity.PlacementTestResult;
import com.example.Brainio.entity.SkillAssessment;
import com.example.Brainio.entity.SkillAssessment.SkillType;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.LanguageRepository;
import com.example.Brainio.service.AITutorService;
import com.example.Brainio.service.AdaptiveLearningService;
import com.example.Brainio.service.OfflineModeService;
import com.example.Brainio.service.PlacementTestService;
import com.example.Brainio.service.UserService;
import com.example.Brainio.dto.ApiResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/advanced")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class Phase3ApiController {
    
    private final AdaptiveLearningService adaptiveLearningService;
    private final PlacementTestService placementTestService;
    private final AITutorService aiTutorService;
    private final OfflineModeService offlineModeService;
    private final UserService userService;
    private final LanguageRepository languageRepository;
    
    // ========== ADAPTIVE LEARNING ==========
    
    @GetMapping("/learning-paths")
    public ResponseEntity<ApiResponse<List<LearningPath>>> getUserLearningPaths(
            @AuthenticationPrincipal User user) {
        try {
            List<LearningPath> paths = adaptiveLearningService.getUserLearningPaths(user);
            return ResponseEntity.ok(ApiResponse.success(paths, "Learning paths retrieved successfully"));
        } catch (Exception e) {
            log.error("Error retrieving learning paths for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve learning paths"));
        }
    }
    
    @PostMapping("/learning-paths")
    public ResponseEntity<ApiResponse<LearningPath>> createLearningPath(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId,
            @RequestParam(defaultValue = "0.5") Double initialProficiency) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            LearningPath path = adaptiveLearningService.createOrUpdateLearningPath(user, language, initialProficiency);
            return ResponseEntity.ok(ApiResponse.success(path, "Learning path created successfully"));
        } catch (Exception e) {
            log.error("Error creating learning path for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to create learning path"));
        }
    }
    
    @PostMapping("/skill-assessment")
    public ResponseEntity<ApiResponse<SkillAssessment>> updateSkillAssessment(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId,
            @RequestParam SkillType skillType,
            @RequestParam boolean correct) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            SkillAssessment assessment = adaptiveLearningService.updateSkillAssessment(user, language, skillType, correct);
            return ResponseEntity.ok(ApiResponse.success(assessment, "Skill assessment updated"));
        } catch (Exception e) {
            log.error("Error updating skill assessment for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to update skill assessment"));
        }
    }
    
    @GetMapping("/skill-assessments")
    public ResponseEntity<ApiResponse<List<SkillAssessment>>> getSkillAssessments(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            List<SkillAssessment> assessments = adaptiveLearningService.getUserSkillAssessments(user, language);
            return ResponseEntity.ok(ApiResponse.success(assessments, "Skill assessments retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving skill assessments for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve skill assessments"));
        }
    }
    
    @GetMapping("/recommendations")
    public ResponseEntity<ApiResponse<List<AdaptiveRecommendation>>> getRecommendations(
            @AuthenticationPrincipal User user) {
        try {
            List<AdaptiveRecommendation> recommendations = adaptiveLearningService.getUserRecommendations(user);
            return ResponseEntity.ok(ApiResponse.success(recommendations, "Recommendations retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving recommendations for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve recommendations"));
        }
    }
    
    @PostMapping("/recommendations/{id}/act")
    public ResponseEntity<ApiResponse<String>> actOnRecommendation(
            @PathVariable Long id) {
        try {
            adaptiveLearningService.markRecommendationAsActed(id);
            return ResponseEntity.ok(ApiResponse.success("Recommendation marked as acted upon", "Success"));
        } catch (Exception e) {
            log.error("Error acting on recommendation {}", id, e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to act on recommendation"));
        }
    }
    
    @GetMapping("/progress-analysis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProgressAnalysis(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            Map<String, Object> analysis = adaptiveLearningService.analyzeUserProgress(user, language);
            return ResponseEntity.ok(ApiResponse.success(analysis, "Progress analysis retrieved"));
        } catch (Exception e) {
            log.error("Error analyzing progress for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to analyze progress"));
        }
    }
    
    @GetMapping("/learning-insights")
    public ResponseEntity<ApiResponse<List<String>>> getLearningInsights(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            List<String> insights = adaptiveLearningService.generateLearningInsights(user, language);
            return ResponseEntity.ok(ApiResponse.success(insights, "Learning insights generated"));
        } catch (Exception e) {
            log.error("Error generating insights for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to generate insights"));
        }
    }
    
    // ========== PLACEMENT TESTS ==========
    
    @GetMapping("/placement-tests")
    public ResponseEntity<ApiResponse<List<PlacementTest>>> getPlacementTests(
            @RequestParam Long languageId) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            List<PlacementTest> tests = placementTestService.getAvailableTests(language);
            return ResponseEntity.ok(ApiResponse.success(tests, "Placement tests retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving placement tests for language {}", languageId, e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve placement tests"));
        }
    }
    
    @GetMapping("/placement-tests/recommended")
    public ResponseEntity<ApiResponse<PlacementTest>> getRecommendedTest(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            Optional<PlacementTest> test = placementTestService.getRecommendedTest(language, user);
            if (test.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(test.get(), "Recommended test found"));
            } else {
                return ResponseEntity.ok(ApiResponse.success(null, "No recommended test available"));
            }
        } catch (Exception e) {
            log.error("Error finding recommended test for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to find recommended test"));
        }
    }
    
    @PostMapping("/placement-tests/{testId}/start")
    public ResponseEntity<ApiResponse<PlacementTestResult>> startPlacementTest(
            @AuthenticationPrincipal User user,
            @PathVariable Long testId) {
        try {
            PlacementTest test = placementTestService.getAvailableTests(null).stream()
                .filter(t -> t.getId().equals(testId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Test not found"));
            
            PlacementTestResult result = placementTestService.startTest(user, test);
            return ResponseEntity.ok(ApiResponse.success(result, "Placement test started"));
        } catch (Exception e) {
            log.error("Error starting placement test {} for user {}", testId, user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to start placement test"));
        }
    }
    
    @PostMapping("/placement-tests/results/{resultId}/complete")
    public ResponseEntity<ApiResponse<PlacementTestResult>> completePlacementTest(
            @PathVariable Long resultId,
            @RequestParam int timeSpentMinutes) {
        try {
            PlacementTestResult result = placementTestService.completeTest(resultId, timeSpentMinutes);
            return ResponseEntity.ok(ApiResponse.success(result, "Placement test completed"));
        } catch (Exception e) {
            log.error("Error completing placement test result {}", resultId, e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to complete placement test"));
        }
    }
    
    @GetMapping("/placement-tests/results")
    public ResponseEntity<ApiResponse<List<PlacementTestResult>>> getTestResults(
            @AuthenticationPrincipal User user) {
        try {
            List<PlacementTestResult> results = placementTestService.getUserResults(user);
            return ResponseEntity.ok(ApiResponse.success(results, "Test results retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving test results for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve test results"));
        }
    }
    
    @GetMapping("/proficiency-profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProficiencyProfile(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            Map<String, Object> profile = placementTestService.getUserProficiencyProfile(user, language);
            return ResponseEntity.ok(ApiResponse.success(profile, "Proficiency profile retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving proficiency profile for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve proficiency profile"));
        }
    }
    
    // ========== AI TUTOR ==========
    
    @PostMapping("/ai-tutor/start")
    public ResponseEntity<ApiResponse<AITutorSession>> startAITutorSession(
            @AuthenticationPrincipal User user,
            @RequestParam Long languageId,
            @RequestParam SessionType sessionType,
            @RequestParam String query) {
        try {
            Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new IllegalArgumentException("Language not found"));
            AITutorSession session = aiTutorService.startSession(user, language, sessionType, query);
            return ResponseEntity.ok(ApiResponse.success(session, "AI tutor session started"));
        } catch (Exception e) {
            log.error("Error starting AI tutor session for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to start AI tutor session"));
        }
    }
    
    @PostMapping("/ai-tutor/{sessionId}/message")
    public ResponseEntity<ApiResponse<AITutorSession>> sendMessage(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> messageData) {
        try {
            String message = messageData.get("message");
            AITutorSession session = aiTutorService.sendMessage(sessionId, message);
            return ResponseEntity.ok(ApiResponse.success(session, "Message sent"));
        } catch (Exception e) {
            log.error("Error sending message to AI tutor session {}", sessionId, e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to send message"));
        }
    }
    
    @PostMapping("/ai-tutor/{sessionId}/end")
    public ResponseEntity<ApiResponse<AITutorSession>> endAITutorSession(
            @PathVariable Long sessionId,
            @RequestParam boolean resolved,
            @RequestParam(defaultValue = "0") int rating,
            @RequestParam(defaultValue = "") String feedback) {
        try {
            AITutorSession session = aiTutorService.endSession(sessionId, resolved, rating, feedback);
            return ResponseEntity.ok(ApiResponse.success(session, "AI tutor session ended"));
        } catch (Exception e) {
            log.error("Error ending AI tutor session {}", sessionId, e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to end AI tutor session"));
        }
    }
    
    @GetMapping("/ai-tutor/sessions")
    public ResponseEntity<ApiResponse<List<AITutorSession>>> getAITutorSessions(
            @AuthenticationPrincipal User user) {
        try {
            List<AITutorSession> sessions = aiTutorService.getUserSessions(user);
            return ResponseEntity.ok(ApiResponse.success(sessions, "AI tutor sessions retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving AI tutor sessions for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve AI tutor sessions"));
        }
    }
    
    @GetMapping("/ai-tutor/current")
    public ResponseEntity<ApiResponse<AITutorSession>> getCurrentSession(
            @AuthenticationPrincipal User user) {
        try {
            Optional<AITutorSession> session = aiTutorService.getCurrentActiveSession(user);
            return ResponseEntity.ok(ApiResponse.success(session.orElse(null), "Current session retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving current AI tutor session for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve current session"));
        }
    }
    
    // ========== OFFLINE MODE ==========
    
    @PostMapping("/offline/download")
    public ResponseEntity<ApiResponse<OfflineContent>> requestOfflineDownload(
            @AuthenticationPrincipal User user,
            @RequestParam ContentType contentType,
            @RequestParam Long contentId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "5") Integer priority) {
        try {
            OfflineContent content = offlineModeService.requestDownload(
                user, contentType, contentId, title, description, priority);
            return ResponseEntity.ok(ApiResponse.success(content, "Download requested"));
        } catch (Exception e) {
            log.error("Error requesting offline download for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to request download"));
        }
    }
    
    @GetMapping("/offline/content")
    public ResponseEntity<ApiResponse<List<OfflineContent>>> getOfflineContent(
            @AuthenticationPrincipal User user) {
        try {
            List<OfflineContent> content = offlineModeService.getUserOfflineContent(user);
            return ResponseEntity.ok(ApiResponse.success(content, "Offline content retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving offline content for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve offline content"));
        }
    }
    
    @GetMapping("/offline/downloads")
    public ResponseEntity<ApiResponse<List<OfflineContent>>> getPendingDownloads(
            @AuthenticationPrincipal User user) {
        try {
            List<OfflineContent> downloads = offlineModeService.getPendingDownloads(user);
            return ResponseEntity.ok(ApiResponse.success(downloads, "Pending downloads retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving pending downloads for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve pending downloads"));
        }
    }
    
    @DeleteMapping("/offline/content/{contentId}")
    public ResponseEntity<ApiResponse<String>> deleteOfflineContent(
            @PathVariable Long contentId) {
        try {
            offlineModeService.deleteOfflineContent(contentId);
            return ResponseEntity.ok(ApiResponse.success("Content deleted successfully", "Success"));
        } catch (Exception e) {
            log.error("Error deleting offline content {}", contentId, e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to delete offline content"));
        }
    }
    
    @GetMapping("/offline/storage")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStorageInfo(
            @AuthenticationPrincipal User user) {
        try {
            Map<String, Object> storageInfo = offlineModeService.getStorageInfo(user);
            return ResponseEntity.ok(ApiResponse.success(storageInfo, "Storage info retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving storage info for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to retrieve storage info"));
        }
    }
    
    @PostMapping("/offline/cleanup")
    public ResponseEntity<ApiResponse<String>> cleanupUnusedContent(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "30") int unusedDays) {
        try {
            offlineModeService.cleanupUnusedContent(user, unusedDays);
            return ResponseEntity.ok(ApiResponse.success("Cleanup completed successfully", "Success"));
        } catch (Exception e) {
            log.error("Error cleaning up unused content for user {}", user.getUsername(), e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to cleanup unused content"));
        }
    }
}
