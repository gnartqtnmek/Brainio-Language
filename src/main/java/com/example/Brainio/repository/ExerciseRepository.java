package com.example.Brainio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.Lesson;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    
    List<Exercise> findByLesson(Lesson lesson);
    List<Exercise> findByLessonAndIsActiveTrue(Lesson lesson);
    List<Exercise> findByLessonOrderByOrderNumber(Lesson lesson);
    
    @Query("SELECT e FROM Exercise e WHERE e.lesson = :lesson AND e.type = :type AND e.isActive = true")
    List<Exercise> findByLessonAndType(@Param("lesson") Lesson lesson, @Param("type") Exercise.ExerciseType type);
    
    @Query("SELECT e FROM Exercise e WHERE e.lesson.id = :lessonId AND e.isActive = true ORDER BY e.orderNumber")
    List<Exercise> findByLessonIdAndIsActiveTrueOrderByOrderNumber(@Param("lessonId") Long lessonId);
    
    @Query("SELECT e FROM Exercise e WHERE e.lesson.id = :lessonId ORDER BY e.orderNumber")
    List<Exercise> findByLessonIdOrderByOrderNumber(@Param("lessonId") Long lessonId);
} 