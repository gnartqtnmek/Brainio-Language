package com.example.Brainio.config;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.ExerciseOption;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.CourseRepository;
import com.example.Brainio.repository.ExerciseOptionRepository;
import com.example.Brainio.repository.ExerciseRepository;
import com.example.Brainio.repository.LanguageRepository;
import com.example.Brainio.repository.LessonRepository;
import com.example.Brainio.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    
    private final LanguageRepository languageRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final ExerciseRepository exerciseRepository;
    private final ExerciseOptionRepository exerciseOptionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize languages
        initializeLanguages();
        
        // Initialize courses
        initializeCourses();
        
        // Initialize lessons
        initializeLessons();
        
        // Initialize exercises
        initializeExercises();
        
        // Initialize users
        initializeUsers();
    }
    
    private void initializeLanguages() {
        if (languageRepository.count() == 0) {
            List<Language> languages = Arrays.asList(
                createLanguage("en", "English", "English", "🇺🇸"),
                createLanguage("vi", "Vietnamese", "Tiếng Việt", "🇻🇳"),
                createLanguage("fr", "French", "Français", "🇫🇷"),
                createLanguage("de", "German", "Deutsch", "🇩🇪"),
                createLanguage("es", "Spanish", "Español", "🇪🇸"),
                createLanguage("ja", "Japanese", "日本語", "🇯🇵"),
                createLanguage("ko", "Korean", "한국어", "🇰🇷"),
                createLanguage("zh", "Chinese", "中文", "🇨🇳")
            );
            languageRepository.saveAll(languages);
        }
    }
    
    private Language createLanguage(String code, String name, String nativeName, String flag) {
        Language language = new Language();
        language.setCode(code);
        language.setName(name);
        language.setNativeName(nativeName);
        language.setFlag(flag);
        language.setDescription("Learn " + name + " with interactive lessons");
        language.setIsActive(true);
        return language;
    }
    
    private void initializeCourses() {
        if (courseRepository.count() == 0) {
            Language english = languageRepository.findByCode("en").orElse(null);
            Language vietnamese = languageRepository.findByCode("vi").orElse(null);
            
            if (english != null) {
                List<Course> englishCourses = Arrays.asList(
                    createCourse("English Basics", "Learn fundamental English vocabulary and grammar", english, 1),
                    createCourse("English Conversation", "Practice everyday English conversations", english, 2),
                    createCourse("Business English", "Master professional English for the workplace", english, 3)
                );
                courseRepository.saveAll(englishCourses);
            }
            
            if (vietnamese != null) {
                List<Course> vietnameseCourses = Arrays.asList(
                    createCourse("Vietnamese Basics", "Learn fundamental Vietnamese vocabulary and grammar", vietnamese, 1),
                    createCourse("Vietnamese Conversation", "Practice everyday Vietnamese conversations", vietnamese, 2)
                );
                courseRepository.saveAll(vietnameseCourses);
            }
        }
    }
    
    private Course createCourse(String name, String description, Language language, Integer level) {
        Course course = new Course();
        course.setName(name);
        course.setDescription(description);
        course.setLanguage(language);
        course.setLevel(level);
        course.setIsActive(true);
        return course;
    }
    
    private void initializeLessons() {
        if (lessonRepository.count() == 0) {
            List<Course> courses = courseRepository.findAll();
            
            for (Course course : courses) {
                if (course.getName().contains("Basics")) {
                    List<Lesson> lessons = Arrays.asList(
                        createLesson("Greetings", "Learn basic greetings and introductions", course, 1, Lesson.LessonType.VOCABULARY),
                        createLesson("Numbers", "Learn to count from 1 to 100", course, 2, Lesson.LessonType.VOCABULARY),
                        createLesson("Basic Grammar", "Learn fundamental grammar rules", course, 3, Lesson.LessonType.GRAMMAR),
                        createLesson("Listening Practice", "Improve your listening skills", course, 4, Lesson.LessonType.LISTENING)
                    );
                    lessonRepository.saveAll(lessons);
                }
            }
        }
    }
    
    private Lesson createLesson(String title, String description, Course course, Integer orderNumber, Lesson.LessonType type) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setDescription(description);
        lesson.setCourse(course);
        lesson.setOrderNumber(orderNumber);
        lesson.setType(type);
        lesson.setIsActive(true);
        return lesson;
    }
    
    private void initializeExercises() {
        if (exerciseRepository.count() == 0) {
            List<Lesson> lessons = lessonRepository.findAll();
            
            for (Lesson lesson : lessons) {
                if (lesson.getTitle().equals("Greetings")) {
                    List<Exercise> exercises = Arrays.asList(
                        createExercise("What does 'Hello' mean?", "Choose the correct meaning", lesson, 1, Exercise.ExerciseType.MULTIPLE_CHOICE, "A greeting"),
                        createExercise("Translate 'Good morning'", "Select the correct translation", lesson, 2, Exercise.ExerciseType.MULTIPLE_CHOICE, "Chào buổi sáng"),
                        createExercise("Complete the greeting: 'Good ___'", "Fill in the blank", lesson, 3, Exercise.ExerciseType.FILL_BLANK, "evening")
                    );
                    exerciseRepository.saveAll(exercises);
                    
                    // Add options for multiple choice exercises
                    for (Exercise exercise : exercises) {
                        if (exercise.getType() == Exercise.ExerciseType.MULTIPLE_CHOICE) {
                            List<ExerciseOption> options = Arrays.asList(
                                createOption("A greeting", exercise, 1, true),
                                createOption("A farewell", exercise, 2, false),
                                createOption("A question", exercise, 3, false),
                                createOption("A command", exercise, 4, false)
                            );
                            exerciseOptionRepository.saveAll(options);
                        }
                    }
                }
            }
        }
    }
    
    private Exercise createExercise(String question, String instruction, Lesson lesson, Integer orderNumber, 
                                  Exercise.ExerciseType type, String correctAnswer) {
        Exercise exercise = new Exercise();
        exercise.setQuestion(question);
        exercise.setInstruction(instruction);
        exercise.setLesson(lesson);
        exercise.setOrderNumber(orderNumber);
        exercise.setType(type);
        exercise.setCorrectAnswer(correctAnswer);
        exercise.setPoints(10);
        exercise.setIsActive(true);
        return exercise;
    }
    
    private ExerciseOption createOption(String text, Exercise exercise, Integer orderNumber, Boolean isCorrect) {
        ExerciseOption option = new ExerciseOption();
        option.setText(text);
        option.setExercise(exercise);
        option.setOrderNumber(orderNumber);
        option.setIsCorrect(isCorrect);
        return option;
    }
    
    private void initializeUsers() {
        if (userRepository.count() == 0) {
            log.info("Initializing users...");
            
            // Tạo tài khoản quản lý hệ thống (pre-created)
            User systemAdmin = new User();
            systemAdmin.setUsername("system_admin");
            systemAdmin.setPassword(passwordEncoder.encode("admin123"));
            systemAdmin.setEmail("system.admin@brainio.com");
            systemAdmin.setFirstName("System");
            systemAdmin.setLastName("Administrator");
            systemAdmin.setRole(User.Role.SYSTEM_ADMIN);
            systemAdmin.setTotalPoints(0);
            systemAdmin.setCurrentStreak(0);
            systemAdmin.setMaxStreak(0);
            systemAdmin.setIsActive(true);
            systemAdmin.setEmailVerified(true); // Admin không cần xác nhận email
            systemAdmin.setCreatedAt(LocalDateTime.now());
            systemAdmin.setUpdatedAt(LocalDateTime.now());
            userRepository.save(systemAdmin);
            log.info("Created SYSTEM_ADMIN user: system_admin");
            
            // Tạo tài khoản quản lý người học (được tạo bởi SYSTEM_ADMIN)
            User studentManager = new User();
            studentManager.setUsername("student_manager");
            studentManager.setPassword(passwordEncoder.encode("manager123"));
            studentManager.setEmail("student.manager@brainio.com");
            studentManager.setFirstName("Student");
            studentManager.setLastName("Manager");
            studentManager.setRole(User.Role.STUDENT_MANAGER);
            studentManager.setTotalPoints(0);
            studentManager.setCurrentStreak(0);
            studentManager.setMaxStreak(0);
            studentManager.setIsActive(true);
            studentManager.setEmailVerified(true); // Manager không cần xác nhận email
            studentManager.setCreatedAt(LocalDateTime.now());
            studentManager.setUpdatedAt(LocalDateTime.now());
            userRepository.save(studentManager);
            log.info("Created STUDENT_MANAGER user: student_manager");
            
            // Tạo tài khoản quản lý bài học (được tạo bởi SYSTEM_ADMIN)
            User lessonManager = new User();
            lessonManager.setUsername("lesson_manager");
            lessonManager.setPassword(passwordEncoder.encode("lesson123"));
            lessonManager.setEmail("lesson.manager@brainio.com");
            lessonManager.setFirstName("Lesson");
            lessonManager.setLastName("Manager");
            lessonManager.setRole(User.Role.LESSON_MANAGER);
            lessonManager.setTotalPoints(0);
            lessonManager.setCurrentStreak(0);
            lessonManager.setMaxStreak(0);
            lessonManager.setIsActive(true);
            lessonManager.setEmailVerified(true); // Manager không cần xác nhận email
            lessonManager.setCreatedAt(LocalDateTime.now());
            lessonManager.setUpdatedAt(LocalDateTime.now());
            userRepository.save(lessonManager);
            log.info("Created LESSON_MANAGER user: lesson_manager");
            
            // Tạo tài khoản người học mẫu (đăng ký tự do)
            User demoStudent = new User();
            demoStudent.setUsername("demo_student");
            String studentPassword = "123456"; // Mật khẩu đơn giản hơn
            demoStudent.setPassword(passwordEncoder.encode(studentPassword));
            demoStudent.setEmail("demo.student@brainio.com");
            demoStudent.setFirstName("Demo");
            demoStudent.setLastName("Student");
            demoStudent.setRole(User.Role.STUDENT);
            demoStudent.setTotalPoints(150);
            demoStudent.setCurrentStreak(3);
            demoStudent.setMaxStreak(7);
            demoStudent.setIsActive(true);
            demoStudent.setEmailVerified(true); // Demo student đã xác nhận email
            demoStudent.setCreatedAt(LocalDateTime.now());
            demoStudent.setUpdatedAt(LocalDateTime.now());
            userRepository.save(demoStudent);
            log.info("Created STUDENT user: demo_student with password: {}", studentPassword);
            
            // Tạo thêm tài khoản student test
            User testStudent = new User();
            testStudent.setUsername("test_student");
            String testPassword = "password"; // Mật khẩu rất đơn giản
            testStudent.setPassword(passwordEncoder.encode(testPassword));
            testStudent.setEmail("test.student@brainio.com");
            testStudent.setFirstName("Test");
            testStudent.setLastName("Student");
            testStudent.setRole(User.Role.STUDENT);
            testStudent.setTotalPoints(50);
            testStudent.setCurrentStreak(1);
            testStudent.setMaxStreak(1);
            testStudent.setIsActive(true);
            testStudent.setEmailVerified(true);
            testStudent.setCreatedAt(LocalDateTime.now());
            testStudent.setUpdatedAt(LocalDateTime.now());
            userRepository.save(testStudent);
            log.info("Created TEST STUDENT user: test_student with password: {}", testPassword);
            
            log.info("Users initialization completed!");
        } else {
            // Kiểm tra và cập nhật tài khoản demo_student nếu cần
            User existingDemoStudent = userRepository.findByUsername("demo_student").orElse(null);
            if (existingDemoStudent != null) {
                // Cập nhật mật khẩu để đảm bảo hoạt động
                String newPassword = "123456";
                existingDemoStudent.setPassword(passwordEncoder.encode(newPassword));
                existingDemoStudent.setIsActive(true);
                existingDemoStudent.setEmailVerified(true);
                existingDemoStudent.setUpdatedAt(LocalDateTime.now());
                userRepository.save(existingDemoStudent);
                log.info("Updated existing demo_student password to: {}", newPassword);
            }
            
            // Kiểm tra và tạo tài khoản test_student nếu chưa có
            User existingTestStudent = userRepository.findByUsername("test_student").orElse(null);
            if (existingTestStudent == null) {
                User testStudent = new User();
                testStudent.setUsername("test_student");
                String testPassword = "password";
                testStudent.setPassword(passwordEncoder.encode(testPassword));
                testStudent.setEmail("test.student@brainio.com");
                testStudent.setFirstName("Test");
                testStudent.setLastName("Student");
                testStudent.setRole(User.Role.STUDENT);
                testStudent.setTotalPoints(50);
                testStudent.setCurrentStreak(1);
                testStudent.setMaxStreak(1);
                testStudent.setIsActive(true);
                testStudent.setEmailVerified(true);
                testStudent.setCreatedAt(LocalDateTime.now());
                testStudent.setUpdatedAt(LocalDateTime.now());
                userRepository.save(testStudent);
                log.info("Created TEST STUDENT user: test_student with password: {}", testPassword);
            }
        }
    }
} 