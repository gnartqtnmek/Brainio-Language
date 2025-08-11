package com.example.Brainio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserProgress;

@Repository
@Transactional
public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    
    List<UserProgress> findByUser(User user);
    Optional<UserProgress> findByUserAndLesson(User user, Lesson lesson);
    
    @Query("SELECT up FROM UserProgress up WHERE up.user = :user AND up.status = :status")
    List<UserProgress> findByUserAndStatus(@Param("user") User user, @Param("status") UserProgress.ProgressStatus status);
    
    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.status = :status")
    long countCompletedLessonsByUser(@Param("user") User user, @Param("status") UserProgress.ProgressStatus status);
    
    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.status = :status")
    long countMasteredLessonsByUser(@Param("user") User user, @Param("status") UserProgress.ProgressStatus status);
    
    @Query("SELECT up FROM UserProgress up WHERE up.user = :user AND up.lastAttemptAt IS NOT NULL ORDER BY up.lastAttemptAt DESC")
    List<UserProgress> findRecentProgressByUser(@Param("user") User user);
    
    // Find by user ordered by update time  
    List<UserProgress> findByUserOrderByUpdatedAtDesc(User user);
    
    // Count completed lessons for user - simplified query
    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user = :user AND up.status IN ('COMPLETED', 'MASTERED')")
    long countByUserAndCompletedTrue(@Param("user") User user);
} 