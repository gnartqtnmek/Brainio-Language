package com.example.Brainio.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.User;
import com.example.Brainio.service.CourseService;
import com.example.Brainio.service.LessonService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseService courseService;
    private final LessonService lessonService;
    private final UserService userService;
    
    @GetMapping("/courses")
    public String courses(Model model, @RequestParam(required = false) String language) {
        List<Course> courses;
        if (language != null && !language.isEmpty()) {
            courses = courseService.getCoursesByLanguage(language);
        } else {
            courses = courseService.getAllActiveCourses();
        }
        
        model.addAttribute("courses", courses);
        model.addAttribute("languages", courseService.getAllActiveLanguages());
        model.addAttribute("selectedLanguage", language);
        return "courses";
    }
    
    @GetMapping("/courses/{courseId}")
    public String courseDetail(@PathVariable Long courseId, Model model) {
        Course course = courseService.getCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        // Check if user is authenticated
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = null;
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getName())) {
            String username = authentication.getName();
            user = userService.findByUsername(username).orElse(null);
        }
        
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.getLessonsByCourse(courseId));
        model.addAttribute("user", user);
        return "course-detail";
    }
    
    @GetMapping("/courses/{courseId}/lessons/{lessonId}")
    public String lessonDetail(@PathVariable Long courseId, 
                             @PathVariable Long lessonId, 
                             Model model) {
        Course course = courseService.getCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        var lesson = lessonService.getLessonById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        
        // Check if user is authenticated
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = null;
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getName())) {
            String username = authentication.getName();
            user = userService.findByUsername(username).orElse(null);
        }
        
        model.addAttribute("course", course);
        model.addAttribute("lesson", lesson);
        model.addAttribute("user", user);
        return "lesson-detail";
    }
    
    @GetMapping("/languages")
    public String languages(Model model) {
        model.addAttribute("languages", courseService.getAllActiveLanguages());
        return "languages";
    }
    
    @GetMapping("/languages/{languageCode}")
    public String languageCourses(@PathVariable String languageCode, Model model) {
        Language language = courseService.getLanguageByCode(languageCode)
                .orElseThrow(() -> new RuntimeException("Language not found"));
        
        List<Course> courses = courseService.getCoursesByLanguage(languageCode);
        
        model.addAttribute("language", language);
        model.addAttribute("courses", courses);
        return "language-courses";
    }
} 