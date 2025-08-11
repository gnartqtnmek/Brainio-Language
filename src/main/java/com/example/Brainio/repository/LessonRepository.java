package com.example.Brainio.repository;

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    
    List<Lesson> findByCourse(Course course);
    List<Lesson> findByCourseAndIsActiveTrue(Course course);
    List<Lesson> findByCourseOrderByOrderNumber(Course course);
    
    @Query("SELECT l FROM Lesson l WHERE l.course = :course AND l.type = :type AND l.isActive = true")
    List<Lesson> findByCourseAndType(@Param("course") Course course, @Param("type") Lesson.LessonType type);
    
    @Query("SELECT l FROM Lesson l WHERE l.course.id = :courseId AND l.isActive = true ORDER BY l.orderNumber")
    List<Lesson> findByCourseIdOrderByOrderNumber(@Param("courseId") Long courseId);
} 