package com.example.Brainio.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.SystemLog;
import com.example.Brainio.entity.User;
import com.example.Brainio.service.CourseService;
import com.example.Brainio.service.ProgressService;
import com.example.Brainio.service.SystemLogService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class DashboardController {
    
    private final CourseService courseService;
    private final UserService userService;
    private final ProgressService progressService;
    private final SystemLogService systemLogService;
    
    @GetMapping("/")
    public String home() {
        return "home";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            log.info("Dashboard request received");
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            log.info("User requesting dashboard: {}", username);
            
            User user = userService.findByUsername(username).orElse(null);
            if (user == null) {
                log.warn("User not found for username: {}", username);
                return "redirect:/login";
            }
            
            log.info("User {} has role: {}", username, user.getRole());
            
            // Chuyển hướng dựa trên role
            switch (user.getRole()) {
                case SYSTEM_ADMIN:
                case STUDENT_MANAGER:
                case LESSON_MANAGER:
                    log.info("Redirecting user {} to admin dashboard", username);
                    return "redirect:/admin/dashboard";
                case STUDENT:
                default:
                    log.info("Loading student dashboard for user: {}", username);
                    // Hiển thị dashboard cho người học
                    model.addAttribute("user", user);
                    
                    // Load courses với xử lý lỗi tốt hơn
                    try {
                        List<Course> courses = courseService.getAllActiveCourses();
                        model.addAttribute("courses", courses);
                        log.info("Loaded {} active courses for user {}", courses.size(), username);
                    } catch (Exception e) {
                        log.error("Error loading courses for user {}: {}", username, e.getMessage(), e);
                        model.addAttribute("courses", List.of());
                        model.addAttribute("courseError", "Không thể tải danh sách khóa học");
                    }
                    
                    // Load languages với xử lý lỗi tốt hơn
                    try {
                        var languages = courseService.getAllActiveLanguages();
                        model.addAttribute("languages", languages);
                        log.info("Loaded {} active languages for user {}", languages.size(), username);
                    } catch (Exception e) {
                        log.error("Error loading languages for user {}: {}", username, e.getMessage(), e);
                        model.addAttribute("languages", List.of());
                        model.addAttribute("languageError", "Không thể tải danh sách ngôn ngữ");
                    }
                    
                    // Load progress với xử lý lỗi tốt hơn
                    try {
                        var recentProgress = progressService.getRecentProgress(user);
                        model.addAttribute("recentProgress", recentProgress);
                        log.info("Loaded {} recent progress items for user {}", recentProgress.size(), username);
                    } catch (Exception e) {
                        log.error("Error loading recent progress for user {}: {}", username, e.getMessage(), e);
                        model.addAttribute("recentProgress", List.of());
                        model.addAttribute("progressError", "Không thể tải tiến độ học tập");
                    }
                    
                    // Load completed lessons count với xử lý lỗi tốt hơn
                    try {
                        long completedLessons = progressService.getCompletedLessonsCount(user);
                        model.addAttribute("completedLessons", completedLessons);
                        log.info("User {} has {} completed lessons", username, completedLessons);
                    } catch (Exception e) {
                        log.error("Error getting completed lessons count for user {}: {}", username, e.getMessage(), e);
                        model.addAttribute("completedLessons", 0L);
                        model.addAttribute("completedLessonsError", "Không thể tải số bài học đã hoàn thành");
                    }
                    
                    // Load mastered lessons count với xử lý lỗi tốt hơn
                    try {
                        long masteredLessons = progressService.getMasteredLessonsCount(user);
                        model.addAttribute("masteredLessons", masteredLessons);
                        log.info("User {} has {} mastered lessons", username, masteredLessons);
                    } catch (Exception e) {
                        log.error("Error getting mastered lessons count for user {}: {}", username, e.getMessage(), e);
                        model.addAttribute("masteredLessons", 0L);
                        model.addAttribute("masteredLessonsError", "Không thể tải số bài học đã thành thạo");
                    }
                    
                    // Add lessonsCompleted from user entity
                    model.addAttribute("lessonsCompleted", user.getLessonsCompleted() != null ? user.getLessonsCompleted() : 0);
                    
                    log.info("Dashboard loaded successfully for user: {}", username);
                    return "dashboard";
            }
        } catch (Exception e) {
            // Log lỗi và trả về trang lỗi
            String username = "unknown";
            try {
                username = SecurityContextHolder.getContext().getAuthentication().getName();
            } catch (Exception ex) {
                log.error("Could not get username from security context", ex);
            }
            log.error("Error in dashboard for user {}: {}", username, e.getMessage(), e);
            return "error/500";
        }
    }
    
    @GetMapping("/leaderboard")
    public String leaderboard(Model model) {
        List<User> topUsersByPoints = userService.getTopUsersByPoints();
        List<User> topUsersByStreak = userService.getTopUsersByStreak();
        
        // Calculate statistics
        List<User> allUsers = userService.findByRole(User.Role.STUDENT);
        long totalUsers = allUsers.size();
        double averagePoints = allUsers.stream()
            .mapToInt(User::getTotalPoints)
            .average()
            .orElse(0.0);
        double averageStreak = allUsers.stream()
            .mapToInt(User::getCurrentStreak)
            .average()
            .orElse(0.0);
        
        model.addAttribute("topUsersByPoints", topUsersByPoints);
        model.addAttribute("topUsersByStreak", topUsersByStreak);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("averagePoints", averagePoints);
        model.addAttribute("averageStreak", averageStreak);
        return "leaderboard";
    }
    
    @GetMapping("/profile")
    public String profile(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.findByUsername(username).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        // Truyền dữ liệu cần thiết cho template
        model.addAttribute("user", user);
        model.addAttribute("progress", progressService.getUserProgressList(user));
        model.addAttribute("completedLessons", progressService.getCompletedLessonsCount(user));
        model.addAttribute("masteredLessons", progressService.getMasteredLessonsCount(user));
        
        // Thêm thống kê hệ thống cho SYSTEM_ADMIN
        if (user.getRole() == User.Role.SYSTEM_ADMIN) {
            // Tạo đối tượng thống kê hệ thống
            SystemStats systemStats = new SystemStats();
            
            // Đếm tổng số người dùng
            List<User> allUsers = userService.findByRoleIn(List.of(User.Role.STUDENT, User.Role.STUDENT_MANAGER, User.Role.LESSON_MANAGER, User.Role.SYSTEM_ADMIN));
            systemStats.setTotalUsers(allUsers.size());
            
            // Đếm người dùng đang hoạt động
            long activeUsers = allUsers.stream().filter(User::getIsActive).count();
            systemStats.setActiveUsers(activeUsers);
            
            // Đếm tổng số khóa học
            List<Course> allCourses = courseService.getAllActiveCourses();
            systemStats.setTotalCourses(allCourses.size());
            
            // Đếm tổng số bài học (tạm thời để 0, có thể cập nhật sau)
            systemStats.setTotalLessons(0);
            
            // Lấy hoạt động gần đây của hệ thống
            List<SystemLog> recentSystemLogs = systemLogService.getAllLogs().stream()
                .limit(10) // Chỉ lấy 10 hoạt động gần nhất
                .toList();
            
            model.addAttribute("systemStats", systemStats);
            model.addAttribute("recentSystemLogs", recentSystemLogs);
        }
        
        return "profile";
    }
    
    // Inner class để chứa thống kê hệ thống
    public static class SystemStats {
        private long totalUsers;
        private long totalCourses;
        private long totalLessons;
        private long activeUsers;
        
        // Getters and Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getTotalCourses() { return totalCourses; }
        public void setTotalCourses(long totalCourses) { this.totalCourses = totalCourses; }
        
        public long getTotalLessons() { return totalLessons; }
        public void setTotalLessons(long totalLessons) { this.totalLessons = totalLessons; }
        
        public long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String firstName,
                              @RequestParam String lastName,
                              @RequestParam String email,
                              RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.findByUsername(username).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            // Cập nhật thông tin cơ bản
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            
            userService.updateUserProfile(user.getId(), user);
            redirectAttributes.addFlashAttribute("success", "Hồ sơ đã được cập nhật thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi cập nhật hồ sơ: " + e.getMessage());
        }
        
        return "redirect:/profile";
    }
} 