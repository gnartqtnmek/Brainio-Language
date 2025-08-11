package com.example.Brainio.service;

import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Exercise;
import com.example.Brainio.repository.LessonRepository;
import com.example.Brainio.repository.CourseRepository;
import com.example.Brainio.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LessonService {
    
    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final ExerciseRepository exerciseRepository;
    
    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }
    
    public List<Lesson> getLessonsByCourse(Long courseId) {
        Optional<Course> course = courseRepository.findById(courseId);
        if (course.isPresent()) {
            return lessonRepository.findByCourseIdOrderByOrderNumber(courseId);
        }
        return List.of();
    }
    
    public List<Lesson> getActiveLessons() {
        return lessonRepository.findAll().stream()
                .filter(Lesson::getIsActive)
                .toList();
    }
    
    public List<Lesson> getLessonsByType(Lesson.LessonType type) {
        return lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getType() == type && lesson.getIsActive())
                .toList();
    }
    
    public Optional<Lesson> getLessonById(Long lessonId) {
        return lessonRepository.findById(lessonId);
    }
    
    public Lesson createLesson(Lesson lesson) {
        // Validate course exists
        if (lesson.getCourse() != null && lesson.getCourse().getId() != null) {
            courseRepository.findById(lesson.getCourse().getId())
                .orElseThrow(() -> new RuntimeException("Course not found"));
        }
        
        return lessonRepository.save(lesson);
    }
    
    public Lesson updateLesson(Long lessonId, Lesson updatedLesson) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        
        lesson.setTitle(updatedLesson.getTitle());
        lesson.setDescription(updatedLesson.getDescription());
        lesson.setImage(updatedLesson.getImage());
        lesson.setOrderNumber(updatedLesson.getOrderNumber());
        lesson.setType(updatedLesson.getType());
        lesson.setIsActive(updatedLesson.getIsActive());
        
        return lessonRepository.save(lesson);
    }
    
    public void deleteLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        
        // Check if lesson has exercises
        List<Exercise> exercises = exerciseRepository.findByLessonIdOrderByOrderNumber(lessonId);
        if (!exercises.isEmpty()) {
            throw new RuntimeException("Cannot delete lesson with existing exercises");
        }
        
        lessonRepository.delete(lesson);
    }
    
    public void toggleLessonStatus(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        
        lesson.setIsActive(!lesson.getIsActive());
        lessonRepository.save(lesson);
    }
    
    public List<Lesson> searchLessons(String keyword) {
        return lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                                (lesson.getDescription() != null && lesson.getDescription().toLowerCase().contains(keyword.toLowerCase())))
                .toList();
    }
    
    public long getTotalLessonCount() {
        return lessonRepository.count();
    }
    
    public long getActiveLessonCount() {
        return lessonRepository.findAll().stream()
                .filter(Lesson::getIsActive)
                .count();
    }
    
    public List<Lesson> getLessonsByStatus(boolean isActive) {
        return lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getIsActive() == isActive)
                .toList();
    }
    
    public List<Lesson> getLessonsByCourseAndType(Long courseId, Lesson.LessonType type) {
        Optional<Course> course = courseRepository.findById(courseId);
        if (course.isPresent()) {
            return lessonRepository.findByCourseAndType(course.get(), type);
        }
        return List.of();
    }
    
    public List<Lesson> getActiveLessonsByCourse(Long courseId) {
        Optional<Course> course = courseRepository.findById(courseId);
        if (course.isPresent()) {
            return lessonRepository.findByCourseAndIsActiveTrue(course.get());
        }
        return List.of();
    }
} 