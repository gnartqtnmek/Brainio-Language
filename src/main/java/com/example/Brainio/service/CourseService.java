package com.example.Brainio.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Language;
import com.example.Brainio.repository.CourseRepository;
import com.example.Brainio.repository.LanguageRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {
    
    private final CourseRepository courseRepository;
    private final LanguageRepository languageRepository;
    
    public List<Course> getAllActiveCourses() {
        try {
            log.info("Getting all active courses");
            List<Course> courses = courseRepository.findByIsActiveTrue();
            log.info("Found {} active courses", courses.size());
            return courses != null ? courses : List.of();
        } catch (Exception e) {
            log.error("Error getting active courses: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    public List<Course> getAllCourses() {
        try {
            log.info("Getting all courses");
            List<Course> courses = courseRepository.findAll();
            log.info("Found {} total courses", courses.size());
            return courses != null ? courses : List.of();
        } catch (Exception e) {
            log.error("Error getting all courses: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    public List<Course> getCoursesByLanguage(String languageCode) {
        try {
            if (languageCode == null || languageCode.trim().isEmpty()) {
                log.warn("Language code is null or empty");
                return List.of();
            }
            log.info("Getting courses for language: {}", languageCode);
            List<Course> courses = courseRepository.findByLanguageCode(languageCode);
            log.info("Found {} courses for language {}", courses.size(), languageCode);
            return courses != null ? courses : List.of();
        } catch (Exception e) {
            log.error("Error getting courses by language {}: {}", languageCode, e.getMessage(), e);
            return List.of();
        }
    }
    
    public List<Course> getCoursesByLanguageAndLevel(String languageCode, Integer level) {
        try {
            if (languageCode == null || languageCode.trim().isEmpty()) {
                log.warn("Language code is null or empty");
                return List.of();
            }
            if (level == null) {
                log.warn("Level is null");
                return List.of();
            }
            log.info("Getting courses for language: {} and level: {}", languageCode, level);
            Optional<Language> language = languageRepository.findByCode(languageCode);
            if (language.isPresent()) {
                List<Course> courses = courseRepository.findByLanguageAndLevel(language.get(), level);
                log.info("Found {} courses for language {} and level {}", courses.size(), languageCode, level);
                return courses != null ? courses : List.of();
            }
            log.warn("Language not found for code: {}", languageCode);
            return List.of();
        } catch (Exception e) {
            log.error("Error getting courses by language and level: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    public Optional<Course> getCourseById(Long courseId) {
        try {
            if (courseId == null) {
                log.warn("Course ID is null");
                return Optional.empty();
            }
            log.info("Getting course by ID: {}", courseId);
            Optional<Course> course = courseRepository.findById(courseId);
            if (course.isPresent()) {
                log.info("Found course: {}", course.get().getName());
            } else {
                log.warn("Course not found for ID: {}", courseId);
            }
            return course;
        } catch (Exception e) {
            log.error("Error getting course by ID {}: {}", courseId, e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    public Course createCourse(Course course) {
        try {
            log.info("Creating new course: {}", course.getName());
            Course savedCourse = courseRepository.save(course);
            log.info("Course created successfully with ID: {}", savedCourse.getId());
            return savedCourse;
        } catch (Exception e) {
            log.error("Error creating course: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể tạo khóa học: " + e.getMessage());
        }
    }
    
    public Course updateCourse(Long courseId, Course updatedCourse) {
        try {
            log.info("Updating course with ID: {}", courseId);
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));
            
            course.setName(updatedCourse.getName());
            course.setDescription(updatedCourse.getDescription());
            course.setImage(updatedCourse.getImage());
            course.setLevel(updatedCourse.getLevel());
            course.setIsActive(updatedCourse.getIsActive());
            
            Course savedCourse = courseRepository.save(course);
            log.info("Course updated successfully: {}", savedCourse.getName());
            return savedCourse;
        } catch (Exception e) {
            log.error("Error updating course {}: {}", courseId, e.getMessage(), e);
            throw new RuntimeException("Không thể cập nhật khóa học: " + e.getMessage());
        }
    }
    
    public void deleteCourse(Long courseId) {
        try {
            log.info("Deleting course with ID: {}", courseId);
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));
            course.setIsActive(false);
            courseRepository.save(course);
            log.info("Course deleted successfully: {}", course.getName());
        } catch (Exception e) {
            log.error("Error deleting course {}: {}", courseId, e.getMessage(), e);
            throw new RuntimeException("Không thể xóa khóa học: " + e.getMessage());
        }
    }
    
    public List<Language> getAllActiveLanguages() {
        try {
            log.info("Getting all active languages");
            List<Language> languages = languageRepository.findByIsActiveTrue();
            log.info("Found {} active languages", languages.size());
            return languages != null ? languages : List.of();
        } catch (Exception e) {
            log.error("Error getting active languages: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    public Optional<Language> getLanguageByCode(String code) {
        try {
            if (code == null || code.trim().isEmpty()) {
                log.warn("Language code is null or empty");
                return Optional.empty();
            }
            log.info("Getting language by code: {}", code);
            Optional<Language> language = languageRepository.findByCode(code);
            if (language.isPresent()) {
                log.info("Found language: {}", language.get().getName());
            } else {
                log.warn("Language not found for code: {}", code);
            }
            return language;
        } catch (Exception e) {
            log.error("Error getting language by code {}: {}", code, e.getMessage(), e);
            return Optional.empty();
        }
    }
} 