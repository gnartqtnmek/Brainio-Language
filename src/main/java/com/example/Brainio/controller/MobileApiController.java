package com.example.Brainio.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Brainio.dto.ApiResponse;
import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserProgress;
import com.example.Brainio.service.CourseService;
import com.example.Brainio.service.LessonService;
import com.example.Brainio.service.ProgressService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/mobile")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class MobileApiController {
    
    private final CourseService courseService;
    private final LessonService lessonService;
    private final ProgressService progressService;
    private final UserService userService;
    
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(
                    ApiResponse.error("Unauthorized", "Please login to access your profile")
                );
            }
            
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body(
                    ApiResponse.error("User not found", "User not found")
                );
            }
            
            User user = userOpt.get();
            
            // Prepare user data
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("email", user.getEmail());
            userData.put("firstName", user.getFirstName());
            userData.put("lastName", user.getLastName());
            userData.put("role", user.getRole().toString());
            userData.put("level", user.getLevel());
            userData.put("xp", user.getTotalPoints());
            userData.put("streak", user.getCurrentStreak());
            userData.put("totalLessons", user.getLessonsCompleted());
            userData.put("accuracy", 0); // Default value
            userData.put("totalXP", user.getTotalPoints());
            userData.put("longestStreak", user.getMaxStreak());
            userData.put("joinDate", user.getCreatedAt());
            
            return ResponseEntity.ok(ApiResponse.success(userData, "Profile retrieved successfully"));
            
        } catch (Exception e) {
            log.error("Error getting user profile", e);
            return ResponseEntity.status(500).body(
                ApiResponse.error("Internal server error", "Failed to retrieve profile")
            );
        }
    }
    
    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<List<Course>>> getCourses(@RequestParam(required = false) String language) {
        try {
            List<Course> courses;
            if (language != null && !language.isEmpty()) {
                courses = courseService.getCoursesByLanguage(language);
            } else {
                courses = courseService.getAllActiveCourses();
            }
            
            return ResponseEntity.ok(ApiResponse.success(courses, "Courses retrieved successfully"));
            
        } catch (Exception e) {
            log.error("Error getting courses", e);
            return ResponseEntity.status(500).body(
                ApiResponse.error("Internal server error", "Failed to retrieve courses")
            );
        }
    }
    
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCourseDetail(@PathVariable Long courseId) {
        try {
            Optional<Course> courseOpt = courseService.getCourseById(courseId);
            if (courseOpt.isEmpty()) {
                return ResponseEntity.status(404).body(
                    ApiResponse.error("Course not found", "Course not found")
                );
            }
            
            Course course = courseOpt.get();
            List<Lesson> lessons = lessonService.getActiveLessonsByCourse(courseId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("course", course);
            response.put("lessons", lessons);
            response.put("totalLessons", lessons.size());
            
            return ResponseEntity.ok(ApiResponse.success(response, "Course details retrieved successfully"));
            
        } catch (Exception e) {
            log.error("Error getting course details", e);
            return ResponseEntity.status(500).body(
                ApiResponse.error("Internal server error", "Failed to retrieve course details")
            );
        }
    }
    
    @GetMapping("/lessons/{lessonId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLessonDetail(@PathVariable Long lessonId) {
        try {
            Optional<Lesson> lessonOpt = lessonService.getLessonById(lessonId);
            if (lessonOpt.isEmpty()) {
                return ResponseEntity.status(404).body(
                    ApiResponse.error("Lesson not found", "Lesson not found")
                );
            }
            
            Lesson lesson = lessonOpt.get();
            
            // Get user for progress
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<User> userOpt = userService.findByUsername(username);
            User user = userOpt.orElse(null);
            
            UserProgress progress = null;
            if (user != null) {
                progress = progressService.getUserProgress(user, lesson);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("lesson", lesson);
            response.put("progress", progress);
            
            return ResponseEntity.ok(ApiResponse.success(response, "Lesson details retrieved successfully"));
            
        } catch (Exception e) {
            log.error("Error getting lesson details", e);
            return ResponseEntity.status(500).body(
                ApiResponse.error("Internal server error", "Failed to retrieve lesson details")
            );
        }
    }
    
    @PostMapping("/progress/lesson/{lessonId}")
    public ResponseEntity<ApiResponse<UserProgress>> updateLessonProgress(
            @PathVariable Long lessonId,
            @RequestBody Map<String, Object> progressRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(
                    ApiResponse.error("Unauthorized", "Please login to update progress")
                );
            }
            
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body(
                    ApiResponse.error("User not found", "User not found")
                );
            }
            
            User user = userOpt.get();
            
            // Extract progress data
            Boolean completed = (Boolean) progressRequest.get("completed");
            Integer score = (Integer) progressRequest.get("score");
            Integer timeSpent = (Integer) progressRequest.get("timeSpent");
            
            // Get lesson for progress update
            Optional<Lesson> lessonOpt = lessonService.getLessonById(lessonId);
            if (lessonOpt.isEmpty()) {
                return ResponseEntity.status(404).body(
                    ApiResponse.error("Lesson not found", "Lesson not found")
                );
            }
            
            // Update progress
            UserProgress updatedProgress = progressService.updateProgress(
                user, lessonOpt.get(), score, 100 // Assuming max score is 100
            );
            
            return ResponseEntity.ok(ApiResponse.success(updatedProgress, "Progress updated successfully"));
            
        } catch (Exception e) {
            log.error("Error updating lesson progress", e);
            return ResponseEntity.status(500).body(
                ApiResponse.error("Internal server error", "Failed to update progress")
            );
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStats() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(
                    ApiResponse.error("Unauthorized", "Please login to access stats")
                );
            }
            
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body(
                    ApiResponse.error("User not found", "User not found")
                );
            }
            
            User user = userOpt.get();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalXP", user.getTotalPoints());
            stats.put("totalLessons", user.getLessonsCompleted());
            stats.put("streak", user.getCurrentStreak());
            stats.put("accuracy", 0); // Default value
            stats.put("level", user.getLevel());
            
            return ResponseEntity.ok(ApiResponse.success(stats, "Stats retrieved successfully"));
            
        } catch (Exception e) {
            log.error("Error getting user stats", e);
            return ResponseEntity.status(500).body(
                ApiResponse.error("Internal server error", "Failed to retrieve stats")
            );
        }
    }
}
