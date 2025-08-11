package com.example.Brainio.service;

import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserProgress;
import com.example.Brainio.repository.UserProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProgressService {
    
    private final UserProgressRepository userProgressRepository;
    private final UserService userService;
    
    public UserProgress getUserProgress(User user, Lesson lesson) {
        return userProgressRepository.findByUserAndLesson(user, lesson)
                .orElseGet(() -> {
                    UserProgress progress = new UserProgress();
                    progress.setUser(user);
                    progress.setLesson(lesson);
                    progress.setStatus(UserProgress.ProgressStatus.NOT_STARTED);
                    progress.setScore(0);
                    progress.setMaxScore(0);
                    progress.setAttempts(0);
                    return userProgressRepository.save(progress);
                });
    }
    
    public UserProgress updateProgress(User user, Lesson lesson, Integer score, Integer maxScore) {
        UserProgress progress = getUserProgress(user, lesson);
        
        progress.setScore(score);
        progress.setMaxScore(maxScore);
        progress.setAttempts(progress.getAttempts() + 1);
        progress.setLastAttemptAt(LocalDateTime.now());
        
        // Update status based on score
        if (score >= maxScore * 0.8) { // 80% or higher
            progress.setStatus(UserProgress.ProgressStatus.COMPLETED);
            progress.setCompletedAt(LocalDateTime.now());
            
            // Update user points
            userService.updateUserPoints(user.getId(), score);
            
            // Update streak if this is the first completion today
            userService.updateUserStreak(user.getId(), true);
            
            // Increment lessons completed
            userService.incrementUserLessonsCompleted(user.getId());
        } else if (score >= maxScore * 0.6) { // 60% or higher
            progress.setStatus(UserProgress.ProgressStatus.IN_PROGRESS);
        }
        
        return userProgressRepository.save(progress);
    }
    
    public List<UserProgress> getUserProgressList(User user) {
        return userProgressRepository.findByUser(user);
    }
    
    public List<UserProgress> getRecentProgress(User user) {
        try {
            if (user == null) {
                log.warn("User is null in getRecentProgress");
                return List.of();
            }
            log.info("Getting recent progress for user: {}", user.getUsername());
            List<UserProgress> progress = userProgressRepository.findRecentProgressByUser(user);
            log.info("Found {} recent progress items for user {}", progress.size(), user.getUsername());
            return progress != null ? progress : List.of();
        } catch (Exception e) {
            log.error("Error getting recent progress for user {}: {}", 
                user != null ? user.getUsername() : "null", e.getMessage(), e);
            return List.of();
        }
    }
    
    public long getCompletedLessonsCount(User user) {
        try {
            if (user == null) {
                log.warn("User is null in getCompletedLessonsCount");
                return 0L;
            }
            log.info("Getting completed lessons count for user: {}", user.getUsername());
            long count = userProgressRepository.countCompletedLessonsByUser(user, UserProgress.ProgressStatus.COMPLETED);
            log.info("User {} has {} completed lessons", user.getUsername(), count);
            return count;
        } catch (Exception e) {
            log.error("Error getting completed lessons count for user {}: {}", 
                user != null ? user.getUsername() : "null", e.getMessage(), e);
            return 0L;
        }
    }
    
    public long getMasteredLessonsCount(User user) {
        try {
            if (user == null) {
                log.warn("User is null in getMasteredLessonsCount");
                return 0L;
            }
            log.info("Getting mastered lessons count for user: {}", user.getUsername());
            long count = userProgressRepository.countMasteredLessonsByUser(user, UserProgress.ProgressStatus.MASTERED);
            log.info("User {} has {} mastered lessons", user.getUsername(), count);
            return count;
        } catch (Exception e) {
            log.error("Error getting mastered lessons count for user {}: {}", 
                user != null ? user.getUsername() : "null", e.getMessage(), e);
            return 0L;
        }
    }
    
    public List<UserProgress> getProgressByStatus(User user, UserProgress.ProgressStatus status) {
        return userProgressRepository.findByUserAndStatus(user, status);
    }
    
    public void resetProgress(User user, Lesson lesson) {
        Optional<UserProgress> progress = userProgressRepository.findByUserAndLesson(user, lesson);
        if (progress.isPresent()) {
            UserProgress userProgress = progress.get();
            userProgress.setStatus(UserProgress.ProgressStatus.NOT_STARTED);
            userProgress.setScore(0);
            userProgress.setAttempts(0);
            userProgress.setCompletedAt(null);
            userProgressRepository.save(userProgress);
        }
    }
} 