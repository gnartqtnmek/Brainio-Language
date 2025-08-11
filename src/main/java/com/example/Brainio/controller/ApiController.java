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

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.ExerciseOption;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserProgress;
import com.example.Brainio.service.AchievementService;
import com.example.Brainio.service.AudioService;
import com.example.Brainio.service.CourseService;
import com.example.Brainio.service.DailyChallengeService;
import com.example.Brainio.service.ExerciseService;
import com.example.Brainio.service.LessonService;
import com.example.Brainio.service.ProgressService;
import com.example.Brainio.service.StoryService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow cross-origin requests for frontend
public class ApiController {
    
    private final CourseService courseService;
    private final LessonService lessonService;
    private final ExerciseService exerciseService;
    private final ProgressService progressService;
    private final UserService userService;
    private final AudioService audioService;
    private final AchievementService achievementService;
    private final DailyChallengeService dailyChallengeService;
    private final StoryService storyService;
    
    // ========== LANGUAGE & COURSE APIs ==========
    
    @GetMapping("/languages")
    public ResponseEntity<List<Language>> getAllLanguages() {
        try {
            List<Language> languages = courseService.getAllActiveLanguages();
            return ResponseEntity.ok(languages);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses(@RequestParam(required = false) String language) {
        try {
            List<Course> courses;
            if (language != null && !language.isEmpty()) {
                courses = courseService.getCoursesByLanguage(language);
            } else {
                courses = courseService.getAllActiveCourses();
            }
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<Map<String, Object>> getCourseDetail(@PathVariable Long courseId) {
        try {
            Optional<Course> courseOpt = courseService.getCourseById(courseId);
            if (courseOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Course course = courseOpt.get();
            List<Lesson> lessons = lessonService.getActiveLessonsByCourse(courseId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("course", course);
            response.put("lessons", lessons);
            response.put("totalLessons", lessons.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== LESSON & EXERCISE APIs ==========
    
    @GetMapping("/lessons/{lessonId}")
    public ResponseEntity<Map<String, Object>> getLessonDetail(@PathVariable Long lessonId) {
        try {
            Optional<Lesson> lessonOpt = lessonService.getLessonById(lessonId);
            if (lessonOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Lesson lesson = lessonOpt.get();
            List<Exercise> exercises = exerciseService.getActiveExercisesByLesson(lessonId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("lesson", lesson);
            response.put("exercises", exercises);
            response.put("totalExercises", exercises.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/exercises/{exerciseId}")
    public ResponseEntity<Map<String, Object>> getExerciseDetail(@PathVariable Long exerciseId) {
        try {
            Optional<Exercise> exerciseOpt = exerciseService.getExerciseById(exerciseId);
            if (exerciseOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Exercise exercise = exerciseOpt.get();
            List<ExerciseOption> options = exerciseService.getExerciseOptions(exerciseId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("exercise", exercise);
            response.put("options", options);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/exercises/{exerciseId}/submit")
    public ResponseEntity<Map<String, Object>> submitExercise(
            @PathVariable Long exerciseId,
            @RequestBody Map<String, String> submission) {
        try {
            String userAnswer = submission.get("answer");
            if (userAnswer == null) {
                return ResponseEntity.badRequest().build();
            }
            
            // Get current user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = userService.findByUsername(auth.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.status(401).build();
            }
            
            // Submit answer
            ExerciseService.ExerciseSubmissionResult result = 
                exerciseService.submitAnswer(exerciseId, userAnswer, user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("correct", result.isCorrect());
            response.put("points", result.getPointsEarned());
            response.put("correctAnswer", result.getCorrectAnswer());
            response.put("explanation", result.getExplanation());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // ========== PROGRESS APIs ==========
    
    @GetMapping("/progress")
    public ResponseEntity<Map<String, Object>> getUserProgress() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = userService.findByUsername(auth.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.status(401).build();
            }
            
            List<UserProgress> progressList = progressService.getUserProgressList(user);
            List<UserProgress> recentProgress = progressService.getRecentProgress(user);
            long completedLessons = progressService.getCompletedLessonsCount(user);
            long masteredLessons = progressService.getMasteredLessonsCount(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("user", user);
            response.put("progressList", progressList);
            response.put("recentProgress", recentProgress);
            response.put("completedLessons", completedLessons);
            response.put("masteredLessons", masteredLessons);
            response.put("totalPoints", user.getTotalPoints());
            response.put("currentStreak", user.getCurrentStreak());
            response.put("maxStreak", user.getMaxStreak());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/progress/lesson/{lessonId}")
    public ResponseEntity<UserProgress> getLessonProgress(@PathVariable Long lessonId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = userService.findByUsername(auth.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.status(401).build();
            }
            
            Optional<Lesson> lessonOpt = lessonService.getLessonById(lessonId);
            if (lessonOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            UserProgress progress = progressService.getUserProgress(user, lessonOpt.get());
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== USER APIs ==========
    
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = userService.findByUsername(auth.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.status(401).build();
            }
            
            long completedLessons = progressService.getCompletedLessonsCount(user);
            long masteredLessons = progressService.getMasteredLessonsCount(user);
            List<UserProgress> recentProgress = progressService.getRecentProgress(user);
            
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("username", user.getUsername());
            profile.put("email", user.getEmail());
            profile.put("firstName", user.getFirstName());
            profile.put("lastName", user.getLastName());
            profile.put("role", user.getRole());
            profile.put("totalPoints", user.getTotalPoints());
            profile.put("currentStreak", user.getCurrentStreak());
            profile.put("maxStreak", user.getMaxStreak());
            profile.put("completedLessons", completedLessons);
            profile.put("masteredLessons", masteredLessons);
            profile.put("recentProgress", recentProgress);
            profile.put("createdAt", user.getCreatedAt());
            profile.put("lastLoginDate", user.getLastLoginDate());
            
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/leaderboard")
    public ResponseEntity<Map<String, Object>> getLeaderboard() {
        try {
            List<User> topByPoints = userService.getTopUsersByPoints();
            List<User> topByStreak = userService.getTopUsersByStreak();
            
            Map<String, Object> leaderboard = new HashMap<>();
            leaderboard.put("topByPoints", topByPoints.subList(0, Math.min(topByPoints.size(), 10)));
            leaderboard.put("topByStreak", topByStreak.subList(0, Math.min(topByStreak.size(), 10)));
            
            return ResponseEntity.ok(leaderboard);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== STATISTICS APIs ==========
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        try {
            List<Language> languages = courseService.getAllActiveLanguages();
            List<Course> courses = courseService.getAllActiveCourses();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalLanguages", languages.size());
            stats.put("totalCourses", courses.size());
            stats.put("activeLanguages", languages);
            
            // Group courses by language
            Map<String, Long> coursesByLanguage = new HashMap<>();
            for (Course course : courses) {
                String langCode = course.getLanguage().getCode();
                coursesByLanguage.put(langCode, coursesByLanguage.getOrDefault(langCode, 0L) + 1);
            }
            stats.put("coursesByLanguage", coursesByLanguage);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== OAuth2 APIs ==========
    
    @GetMapping("/auth/providers")
    public ResponseEntity<Map<String, Object>> getOAuth2Providers() {
        try {
            Map<String, Object> providers = new HashMap<>();
            providers.put("google", "Sign in with Google");
            providers.put("facebook", "Sign in with Facebook");
            providers.put("local", "Sign in with Email");
            
            Map<String, Object> response = new HashMap<>();
            response.put("providers", providers);
            response.put("oauth2LoginUrl", "/oauth2/authorization/");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== SEARCH APIs ==========
    
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(@RequestParam String query) {
        try {
            // Enhanced search implementation
            List<Course> courses = courseService.getAllActiveCourses().stream()
                .filter(course -> course.getName().toLowerCase().contains(query.toLowerCase()) ||
                               course.getDescription().toLowerCase().contains(query.toLowerCase()))
                .toList();
            
            // Search stories
            var stories = storyService.searchStories(query);
            
            Map<String, Object> results = new HashMap<>();
            results.put("courses", courses);
            results.put("stories", stories);
            results.put("query", query);
            results.put("total", courses.size() + stories.size());
            
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== PHASE 1 NEW APIs: AUDIO & SPEECH ==========
    
    @GetMapping("/audio/{audioId}")
    public ResponseEntity<Map<String, Object>> getAudioDetails(@PathVariable Long audioId) {
        try {
            var audio = audioService.findAudioById(audioId);
            if (audio.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("audio", audio.get());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/exercises/{exerciseId}/submit-speech")
    public ResponseEntity<Map<String, Object>> submitSpeechExercise(
            @PathVariable Long exerciseId,
            @RequestBody Map<String, String> submission) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            String recordedAudioUrl = submission.get("audioUrl");
            String transcribedText = submission.get("transcribedText");
            
            var speechResult = exerciseService.submitSpeechExercise(exerciseId, recordedAudioUrl, transcribedText, user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("speechResult", speechResult);
            response.put("overall_score", speechResult.getOverallScore());
            response.put("accuracy", speechResult.getAccuracyScore());
            response.put("pronunciation", speechResult.getPronunciationScore());
            response.put("fluency", speechResult.getFluencyScore());
            response.put("feedback", speechResult.getFeedback());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/speech/statistics")
    public ResponseEntity<Map<String, Object>> getSpeechStatistics() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var stats = audioService.getUserSpeechStatistics(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("statistics", stats);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ========== PHASE 1 NEW APIs: ACHIEVEMENTS ==========
    
    @GetMapping("/achievements")
    public ResponseEntity<Map<String, Object>> getAllAchievements() {
        try {
            var achievements = achievementService.getAllActiveAchievements();
            
            Map<String, Object> response = new HashMap<>();
            response.put("achievements", achievements);
            response.put("total", achievements.size());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/user/achievements")
    public ResponseEntity<Map<String, Object>> getUserAchievements() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var userAchievements = achievementService.getUserAchievements(user);
            var unnotified = achievementService.getUnnotifiedAchievements(user);
            var statistics = achievementService.getUserAchievementStatistics(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("achievements", userAchievements);
            response.put("unnotified", unnotified);
            response.put("statistics", statistics);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/achievements/mark-notified")
    public ResponseEntity<Map<String, Object>> markAchievementsAsNotified(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> achievementIds = (List<Integer>) request.get("achievementIds");
            List<Long> longIds = achievementIds.stream().map(Integer::longValue).toList();
            
            achievementService.markAchievementsAsNotified(longIds);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Achievements marked as notified");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // ========== PHASE 1 NEW APIs: DAILY CHALLENGES ==========
    
    @GetMapping("/daily-challenges")
    public ResponseEntity<Map<String, Object>> getTodaysChallenges() {
        try {
            var challenges = dailyChallengeService.getTodaysChallenges();
            
            // Auto-generate if no challenges exist
            if (challenges.isEmpty()) {
                challenges = dailyChallengeService.generateDailyChallenges(java.time.LocalDate.now());
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("challenges", challenges);
            response.put("date", java.time.LocalDate.now());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/user/daily-challenges")
    public ResponseEntity<Map<String, Object>> getUserTodaysChallenges() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var userChallenges = dailyChallengeService.getUserTodaysChallenges(user);
            var statistics = dailyChallengeService.getUserChallengeStatistics(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("challenges", userChallenges);
            response.put("statistics", statistics);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/daily-challenges/{challengeId}/start")
    public ResponseEntity<Map<String, Object>> startDailyChallenge(@PathVariable Long challengeId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var challenge = dailyChallengeService.getChallengesForDate(java.time.LocalDate.now())
                    .stream().filter(c -> c.getId().equals(challengeId)).findFirst();
            
            if (challenge.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            var userChallenge = dailyChallengeService.startChallenge(user, challenge.get());
            
            Map<String, Object> response = new HashMap<>();
            response.put("userChallenge", userChallenge);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // ========== PHASE 1 NEW APIs: STORIES ==========
    
    @GetMapping("/stories")
    public ResponseEntity<Map<String, Object>> getAllStories(
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) String type) {
        try {
            List<com.example.Brainio.entity.Story> stories;
            
            if (language != null) {
                var lang = courseService.getAllActiveLanguages().stream()
                        .filter(l -> l.getCode().equalsIgnoreCase(language))
                        .findFirst();
                if (lang.isPresent()) {
                    stories = storyService.getStoriesByLanguage(lang.get());
                } else {
                    stories = storyService.getAllActiveStories();
                }
            } else if (difficulty != null) {
                stories = storyService.getStoriesByDifficulty(difficulty);
            } else if ("featured".equals(type)) {
                stories = storyService.getFeaturedStories();
            } else if ("popular".equals(type)) {
                stories = storyService.getPopularStories();
            } else if ("recent".equals(type)) {
                stories = storyService.getRecentStories();
            } else {
                stories = storyService.getAllActiveStories();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("stories", stories);
            response.put("total", stories.size());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/stories/{storyId}")
    public ResponseEntity<Map<String, Object>> getStoryDetail(@PathVariable Long storyId) {
        try {
            var story = storyService.getStoryById(storyId);
            if (story.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            // Parse story content
            var storyContent = storyService.parseStoryContent(story.get().getContent());
            
            Map<String, Object> response = new HashMap<>();
            response.put("story", story.get());
            response.put("content", storyContent);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/user/stories")
    public ResponseEntity<Map<String, Object>> getUserStoryProgress() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var allProgress = storyService.getUserStoryProgress(user);
            var completedStories = storyService.getUserCompletedStories(user);
            var inProgressStories = storyService.getUserInProgressStories(user);
            var statistics = storyService.getUserStoryStatistics(user);
            var recommendations = storyService.getRecommendedStories(user, 5);
            
            Map<String, Object> response = new HashMap<>();
            response.put("allProgress", allProgress);
            response.put("completed", completedStories);
            response.put("inProgress", inProgressStories);
            response.put("statistics", statistics);
            response.put("recommendations", recommendations);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/stories/{storyId}/start")
    public ResponseEntity<Map<String, Object>> startStory(@PathVariable Long storyId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var story = storyService.getStoryById(storyId);
            if (story.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            var progress = storyService.startStory(user, story.get());
            
            Map<String, Object> response = new HashMap<>();
            response.put("progress", progress);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/stories/{storyId}/progress")
    public ResponseEntity<Map<String, Object>> updateStoryProgress(
            @PathVariable Long storyId,
            @RequestBody Map<String, Object> request) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var story = storyService.getStoryById(storyId);
            if (story.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Integer slideNumber = (Integer) request.get("slideNumber");
            Integer timeSpent = (Integer) request.getOrDefault("timeSpent", 0);
            
            var progress = storyService.updateStoryProgress(user, story.get(), slideNumber);
            
            if (timeSpent > 0) {
                storyService.updateReadingTime(user, story.get(), timeSpent);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("progress", progress);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/stories/{storyId}/complete")
    public ResponseEntity<Map<String, Object>> completeStory(
            @PathVariable Long storyId,
            @RequestBody Map<String, Object> request) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) auth.getPrincipal();
            
            var story = storyService.getStoryById(storyId);
            if (story.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Integer finalScore = (Integer) request.getOrDefault("score", 0);
            Integer correctAnswers = (Integer) request.getOrDefault("correctAnswers", 0);
            Integer totalQuestions = (Integer) request.getOrDefault("totalQuestions", 0);
            
            var progress = storyService.completeStory(user, story.get(), finalScore, correctAnswers, totalQuestions);
            
            Map<String, Object> response = new HashMap<>();
            response.put("progress", progress);
            response.put("pointsEarned", calculateStoryCompletionPoints(story.get(), finalScore));
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // ========== HELPER METHODS ==========
    
    private int calculateStoryCompletionPoints(com.example.Brainio.entity.Story story, int score) {
        int basePoints = story.getDifficulty() * 20;
        int bonusPoints = score >= 90 ? 30 : (score >= 75 ? 15 : 0);
        return basePoints + bonusPoints;
    }
}
