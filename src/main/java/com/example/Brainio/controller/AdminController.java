package com.example.Brainio.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.Brainio.dto.ApiResponse;
import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Lesson;
import com.example.Brainio.entity.User;
import com.example.Brainio.service.CourseService;
import com.example.Brainio.service.LessonService;
import com.example.Brainio.service.SystemLogService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final UserService userService;
    private final CourseService courseService;
    private final LessonService lessonService;
    private final SystemLogService systemLogService;
    
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("currentUser", currentUser);
        
        // Hiển thị thông tin khác nhau tùy theo role
        switch (currentUser.getRole()) {
            case SYSTEM_ADMIN:
                // Thống kê cho SYSTEM_ADMIN - Lấy dữ liệu thật từ backend
                List<User> students = userService.findByRole(User.Role.STUDENT);
                List<User> managers = userService.findByRoleIn(List.of(User.Role.STUDENT_MANAGER, User.Role.LESSON_MANAGER));
                List<Course> allCourses = courseService.getAllActiveCourses();
                List<Lesson> allLessons = lessonService.getAllLessons();
                
                // Tính toán thống kê thật
                long activeStudents = students.stream().filter(User::getIsActive).count();
                long inactiveStudents = students.size() - activeStudents;
                long activeCoursesCount = allCourses.stream().filter(Course::getIsActive).count();
                long draftCoursesCount = allCourses.size() - activeCoursesCount;
                long totalLessonsCount = allLessons.size();
                long activeLessonsCount = allLessons.stream().filter(Lesson::getIsActive).count();
                
                // Tính toán user activity trends (7 ngày gần nhất)
                long newStudentsThisWeek = students.stream()
                    .filter(s -> s.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(7)))
                    .count();
                long newStudentsThisMonth = students.stream()
                    .filter(s -> s.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(30)))
                    .count();
                
                // Tính toán system alerts (courses with 0 lessons)
                long emptyCoursesAlert = allCourses.stream()
                    .filter(c -> allLessons.stream().noneMatch(l -> l.getCourse().getId().equals(c.getId())))
                    .count();
                long totalAlerts = emptyCoursesAlert;
                
                model.addAttribute("students", students);
                model.addAttribute("managers", managers);
                model.addAttribute("allCourses", allCourses);
                model.addAttribute("allLessons", allLessons);
                
                // Thống kê tổng quan
                model.addAttribute("totalUsers", students.size() + managers.size());
                model.addAttribute("activeStudents", activeStudents);
                model.addAttribute("inactiveStudents", inactiveStudents);
                model.addAttribute("totalCourses", allCourses.size());
                model.addAttribute("activeCourses", activeCoursesCount);
                model.addAttribute("draftCourses", draftCoursesCount);
                model.addAttribute("totalLessons", totalLessonsCount);
                model.addAttribute("activeLessons", activeLessonsCount);
                
                // Thống kê hoạt động
                model.addAttribute("newStudentsThisWeek", newStudentsThisWeek);
                model.addAttribute("newStudentsThisMonth", newStudentsThisMonth);
                model.addAttribute("totalAlerts", totalAlerts);
                model.addAttribute("emptyCoursesAlert", emptyCoursesAlert);
                
                // Dữ liệu cho charts
                model.addAttribute("userActivityData", generateUserActivityData(students));
                model.addAttribute("userDistributionData", generateUserDistributionData(students, managers));
                
                return "admin/system-dashboard";
                
            case STUDENT_MANAGER:
                // Thống kê cho STUDENT_MANAGER
                List<User> allStudents = userService.findByRole(User.Role.STUDENT);
                long activeStudentsCount = allStudents.stream().filter(User::getIsActive).count();
                long inactiveStudentsCount = allStudents.size() - activeStudentsCount;
                long newStudents = allStudents.stream()
                    .filter(s -> s.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(7)))
                    .count();
                
                model.addAttribute("students", allStudents);
                model.addAttribute("activeStudents", activeStudentsCount);
                model.addAttribute("inactiveStudents", inactiveStudentsCount);
                model.addAttribute("newStudents", newStudents);
                return "admin/student-manager-dashboard";
                
            case LESSON_MANAGER:
                // Thống kê cho LESSON_MANAGER
                List<Course> lessonManagerCourses = courseService.getAllActiveCourses();
                List<Course> lessonManagerDraftCourses = lessonManagerCourses.stream()
                    .filter(course -> !course.getIsActive())
                    .collect(Collectors.toList());
                
                model.addAttribute("courseCount", lessonManagerCourses.size());
                model.addAttribute("activeCourses", lessonManagerCourses.stream().filter(Course::getIsActive).count());
                model.addAttribute("draftCourses", lessonManagerDraftCourses.size());
                model.addAttribute("totalLessons", lessonService.getTotalLessonCount());
                model.addAttribute("lessonCount", lessonService.getActiveLessonCount());
                return "admin/lesson-manager-dashboard";
                
            default:
                return "redirect:/dashboard";
        }
    }
    
    // SYSTEM_ADMIN - Quản lý tài khoản quản lý
    @GetMapping("/managers")
    public String manageManagers(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null || currentUser.getRole() != User.Role.SYSTEM_ADMIN) {
            return "redirect:/dashboard";
        }
        
        List<User> managers = userService.findByRoleIn(List.of(User.Role.STUDENT_MANAGER, User.Role.LESSON_MANAGER));
        model.addAttribute("managers", managers);
        model.addAttribute("currentUser", currentUser);
        
        return "admin/manage-managers";
    }
    
    @PostMapping("/managers/create")
    public String createManager(@RequestParam String username,
                              @RequestParam String email,
                              @RequestParam String password,
                              @RequestParam String firstName,
                              @RequestParam String lastName,
                              @RequestParam User.Role role,
                              RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null || currentUser.getRole() != User.Role.SYSTEM_ADMIN) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized access");
            return "redirect:/dashboard";
        }
        
        try {
            User newManager = new User();
            newManager.setUsername(username);
            newManager.setEmail(email);
            newManager.setPassword(password);
            newManager.setFirstName(firstName);
            newManager.setLastName(lastName);
            newManager.setRole(role);
            newManager.setIsActive(true);
            newManager.setEmailVerified(true); // Manager không cần xác nhận email
            
            userService.registerManager(newManager);
            redirectAttributes.addFlashAttribute("success", "Tạo tài khoản quản lý thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/managers";
    }
    
    // SYSTEM_ADMIN - Quản lý tài khoản (tất cả người dùng)
    @GetMapping("/accounts")
    public String manageAccounts(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("currentUser", currentUser);
        
        // Lấy dữ liệu người dùng
        List<User> allUsers = new ArrayList<>();
        List<User> students = userService.findByRole(User.Role.STUDENT);
        List<User> managers = userService.findByRoleIn(List.of(User.Role.STUDENT_MANAGER, User.Role.LESSON_MANAGER, User.Role.SYSTEM_ADMIN));
        allUsers.addAll(students);
        allUsers.addAll(managers);
        
        // Tính toán thống kê
        long totalUsers = allUsers.size();
        long activeUsers = allUsers.stream().filter(User::getIsActive).count();
        long inactiveUsers = totalUsers - activeUsers;
        long newUsersThisWeek = allUsers.stream()
            .filter(u -> u.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(7)))
            .count();
        
        model.addAttribute("allUsers", allUsers);
        model.addAttribute("students", students);
        model.addAttribute("managers", managers);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("inactiveUsers", inactiveUsers);
        model.addAttribute("newUsersThisWeek", newUsersThisWeek);
        
        return "admin/manage-accounts";
    }

    // Endpoint mới để map với template manage-accounts.html
    @GetMapping("/manage-accounts")
    public String manageAccountsTemplate(Model model) {
        return manageAccounts(model);
    }

    // API endpoint để lấy thông tin người dùng theo ID
    @GetMapping("/accounts/{userId}")
    @org.springframework.web.bind.annotation.ResponseBody
    public User getUserById(@PathVariable Long userId) {
        return userService.findById(userId)
            .orElseThrow(() -> new com.example.Brainio.exception.ResourceNotFoundException("Không tìm thấy người dùng"));
    }

    // API endpoint để tạo người dùng mới
    @PostMapping("/accounts/create")
    @org.springframework.web.bind.annotation.ResponseBody
    public com.example.Brainio.dto.ApiResponse<String> createUser(@org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> request) {
        try {
            String username = request.get("username");
            String email = request.get("email");
            String password = request.get("password");
            String firstName = request.get("firstName");
            String lastName = request.get("lastName");
            String roleStr = request.get("role");
            
            // Kiểm tra username và email đã tồn tại chưa
            if (userService.findByUsername(username).isPresent()) {
                return com.example.Brainio.dto.ApiResponse.error("Tên đăng nhập đã tồn tại");
            }
            
            if (userService.findByEmail(email).isPresent()) {
                return com.example.Brainio.dto.ApiResponse.error("Email đã tồn tại");
            }
            
            // Tạo người dùng mới
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setRole(User.Role.valueOf(roleStr));
            newUser.setIsActive(true);
            newUser.setCreatedAt(java.time.LocalDateTime.now());
            
            // Sử dụng method registerUser hoặc registerManager tùy theo role
            if (roleStr.equals("STUDENT")) {
                userService.registerUser(newUser);
            } else {
                userService.registerManager(newUser);
            }
            
            return com.example.Brainio.dto.ApiResponse.success("Đã tạo tài khoản thành công");
        } catch (Exception e) {
            return com.example.Brainio.dto.ApiResponse.error("Lỗi: " + e.getMessage());
        }
    }

    // API endpoint để cập nhật người dùng
    @PostMapping("/accounts/update")
    @org.springframework.web.bind.annotation.ResponseBody
    public com.example.Brainio.dto.ApiResponse<String> updateUser(@org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> request) {
        try {
            Long userId = Long.parseLong(request.get("userId"));
            String email = request.get("email");
            String firstName = request.get("firstName");
            String lastName = request.get("lastName");
            String roleStr = request.get("role");
            String isActiveStr = request.get("isActive");
            
            User user = userService.findById(userId)
                .orElseThrow(() -> new com.example.Brainio.exception.ResourceNotFoundException("Không tìm thấy người dùng"));
            
            // Kiểm tra email đã tồn tại chưa (nếu thay đổi)
            if (!email.equals(user.getEmail())) {
                if (userService.findByEmail(email).isPresent()) {
                    return com.example.Brainio.dto.ApiResponse.error("Email đã tồn tại");
                }
            }
            
            // Cập nhật thông tin
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(User.Role.valueOf(roleStr));
            user.setIsActive(Boolean.parseBoolean(isActiveStr));
            
            // Sử dụng method updateUserProfile
            userService.updateUserProfile(userId, user);
            
            return com.example.Brainio.dto.ApiResponse.success("Đã cập nhật người dùng thành công");
        } catch (Exception e) {
            return com.example.Brainio.dto.ApiResponse.error("Lỗi: " + e.getMessage());
        }
    }

    // API endpoint để xóa người dùng
    @org.springframework.web.bind.annotation.DeleteMapping("/accounts/{userId}")
    @org.springframework.web.bind.annotation.ResponseBody
    public com.example.Brainio.dto.ApiResponse<String> deleteUser(@PathVariable Long userId) {
        try {
            User user = userService.findById(userId)
                .orElseThrow(() -> new com.example.Brainio.exception.ResourceNotFoundException("Không tìm thấy người dùng"));
            
            // Không cho phép xóa chính mình
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = userService.findByUsername(auth.getName()).orElse(null);
            if (currentUser != null && currentUser.getId().equals(userId)) {
                return com.example.Brainio.dto.ApiResponse.error("Không thể xóa chính mình");
            }
            
            userService.deleteUser(userId);
            
            return com.example.Brainio.dto.ApiResponse.success("Đã xóa người dùng thành công");
        } catch (Exception e) {
            return com.example.Brainio.dto.ApiResponse.error("Lỗi: " + e.getMessage());
        }
    }

    // API endpoint để khóa/mở khóa người dùng
    @PostMapping("/accounts/{userId}/toggle-status")
    @org.springframework.web.bind.annotation.ResponseBody
    public com.example.Brainio.dto.ApiResponse<String> toggleUserStatus(@PathVariable Long userId) {
        try {
            User user = userService.findById(userId)
                .orElseThrow(() -> new com.example.Brainio.exception.ResourceNotFoundException("Không tìm thấy người dùng"));
            
            // Không cho phép khóa chính mình
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = userService.findByUsername(auth.getName()).orElse(null);
            if (currentUser != null && currentUser.getId().equals(userId)) {
                return com.example.Brainio.dto.ApiResponse.error("Không thể khóa chính mình");
            }
            
            // Toggle trạng thái
            user.setIsActive(!user.getIsActive());
            userService.updateUserProfile(userId, user);
            
            String message = user.getIsActive() ? "Đã mở khóa người dùng thành công" : "Đã khóa người dùng thành công";
            return com.example.Brainio.dto.ApiResponse.success(message);
        } catch (Exception e) {
            return com.example.Brainio.dto.ApiResponse.error("Lỗi: " + e.getMessage());
        }
    }

    // STUDENT_MANAGER - Quản lý người học
    @GetMapping("/students")
    public String manageStudents(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null || 
            (currentUser.getRole() != User.Role.STUDENT_MANAGER && 
             currentUser.getRole() != User.Role.SYSTEM_ADMIN)) {
            return "redirect:/dashboard";
        }
        
        List<User> students = userService.findByRole(User.Role.STUDENT);
        long activeStudents = students.stream().filter(User::getIsActive).count();
        long inactiveStudents = students.size() - activeStudents;
        long newStudents = students.stream()
            .filter(s -> s.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(7)))
            .count();
        
        model.addAttribute("students", students);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activeStudents", activeStudents);
        model.addAttribute("inactiveStudents", inactiveStudents);
        model.addAttribute("newStudents", newStudents);
        
        return "admin/manage-students";
    }
    
    @PostMapping("/students/{userId}/toggle-status")
    public String toggleStudentStatus(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null || 
            (currentUser.getRole() != User.Role.STUDENT_MANAGER && 
             currentUser.getRole() != User.Role.SYSTEM_ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized access");
            return "redirect:/dashboard";
        }
        
        try {
            Optional<User> studentOpt = userService.findById(userId);
            if (studentOpt.isPresent() && studentOpt.get().getRole() == User.Role.STUDENT) {
                User student = studentOpt.get();
                student.setIsActive(!student.getIsActive());
                userService.updateUserProfile(userId, student);
                redirectAttributes.addFlashAttribute("success", 
                    student.getIsActive() ? "Đã mở khóa tài khoản người học" : "Đã khóa tài khoản người học");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/students";
    }
    
    // SYSTEM_ADMIN - Quản lý khóa học
    @GetMapping("/manage-courses")
    public String manageCourses(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("currentUser", currentUser);
        
        // Lấy dữ liệu khóa học
        List<Course> allCourses = courseService.getAllCourses();
        List<Course> activeCourses = courseService.getAllActiveCourses();
        List<Course> draftCourses = allCourses.stream()
            .filter(course -> !course.getIsActive())
            .collect(Collectors.toList());
        
        // Thống kê
        long totalCourses = allCourses.size();
        long activeCoursesCount = activeCourses.size();
        long draftCoursesCount = draftCourses.size();
        long totalLessons = allCourses.stream()
            .mapToLong(course -> course.getLessons() != null ? course.getLessons().size() : 0)
            .sum();
        
        model.addAttribute("totalCourses", totalCourses);
        model.addAttribute("activeCourses", activeCoursesCount);
        model.addAttribute("draftCourses", draftCoursesCount);
        model.addAttribute("totalLessons", totalLessons);
        model.addAttribute("courses", allCourses);
        
        return "admin/manage-courses";
    }

    // API để tạo khóa học mới
    @PostMapping("/courses/create")
    @ResponseBody
    public ApiResponse<Course> createCourse(@RequestBody Course course, 
                                          @AuthenticationPrincipal User currentUser) {
        try {
            if (currentUser == null || currentUser.getRole() != User.Role.SYSTEM_ADMIN) {
                return ApiResponse.<Course>error("Không có quyền tạo khóa học");
            }
            
            // Set default values
            course.setIsActive(true);
            
            Course savedCourse = courseService.createCourse(course);
            
            // Log the action
            systemLogService.logInfo(
                currentUser.getUsername(),
                "CREATE_COURSE",
                "Đã tạo khóa học mới: " + course.getName(),
                "127.0.0.1" // Default IP for now
            );
            
            return ApiResponse.<Course>success(savedCourse, "Khóa học đã được tạo thành công");
        } catch (Exception e) {
            return ApiResponse.<Course>error("Lỗi khi tạo khóa học: " + e.getMessage());
        }
    }
    
    @GetMapping("/lessons")
    public String manageLessons(Model model,
                               @RequestParam(required = false) Long courseId,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) String search) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null || 
            (currentUser.getRole() != User.Role.LESSON_MANAGER && 
             currentUser.getRole() != User.Role.SYSTEM_ADMIN)) {
            return "redirect:/dashboard";
        }
        
        List<Course> allCourses = courseService.getAllActiveCourses();
        List<Lesson> allLessons = lessonService.getAllLessons();
        
        // Filter lessons based on parameters
        List<Lesson> filteredLessons = allLessons.stream()
            .filter(lesson -> courseId == null || lesson.getCourse().getId().equals(courseId))
            .filter(lesson -> status == null || status.isEmpty() || 
                (status.equalsIgnoreCase("active") && lesson.getIsActive()) ||
                (status.equalsIgnoreCase("inactive") && !lesson.getIsActive()))
            .filter(lesson -> search == null || search.isEmpty() || 
                lesson.getTitle().toLowerCase().contains(search.toLowerCase()) ||
                (lesson.getDescription() != null && lesson.getDescription().toLowerCase().contains(search.toLowerCase())))
            .collect(Collectors.toList());
        
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("lessons", filteredLessons);
        model.addAttribute("courses", allCourses);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("status", status);
        model.addAttribute("search", search);
        
        return "admin/manage-lessons";
    }
    
    // Test endpoint để kiểm tra dữ liệu dashboard
    @GetMapping("/admin/test-dashboard")
    public String testDashboard(Model model) {
        // Lấy dữ liệu thật từ backend
        List<User> students = userService.findByRole(User.Role.STUDENT);
        List<User> managers = userService.findByRoleIn(List.of(User.Role.STUDENT_MANAGER, User.Role.LESSON_MANAGER));
        List<Course> allCourses = courseService.getAllActiveCourses();
        List<Lesson> allLessons = lessonService.getAllLessons();
        
        // Tính toán thống kê thật
        long activeStudents = students.stream().filter(User::getIsActive).count();
        long inactiveStudents = students.size() - activeStudents;
        long activeCoursesCount = allCourses.stream().filter(Course::getIsActive).count();
        long draftCoursesCount = allCourses.size() - activeCoursesCount;
        long totalLessonsCount = allLessons.size();
        long activeLessonsCount = allLessons.stream().filter(Lesson::getIsActive).count();
        
        // Tính toán user activity trends (7 ngày gần nhất)
        long newStudentsThisWeek = students.stream()
            .filter(s -> s.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(7)))
            .count();
        long newStudentsThisMonth = students.stream()
            .filter(s -> s.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(30)))
            .count();
        
        // Tính toán system alerts (courses with 0 lessons)
        long emptyCoursesAlert = allCourses.stream()
            .filter(c -> allLessons.stream().noneMatch(l -> l.getCourse().getId().equals(c.getId())))
            .count();
        long totalAlerts = emptyCoursesAlert;
        
        model.addAttribute("students", students);
        model.addAttribute("managers", managers);
        model.addAttribute("allCourses", allCourses);
        model.addAttribute("allLessons", allLessons);
        
        // Thống kê tổng quan
        model.addAttribute("totalUsers", students.size() + managers.size());
        model.addAttribute("activeStudents", activeStudents);
        model.addAttribute("inactiveStudents", inactiveStudents);
        model.addAttribute("totalCourses", allCourses.size());
        model.addAttribute("activeCourses", activeCoursesCount);
        model.addAttribute("draftCourses", draftCoursesCount);
        model.addAttribute("totalLessons", totalLessonsCount);
        model.addAttribute("activeLessons", activeLessonsCount);
        
        // Thống kê hoạt động
        model.addAttribute("newStudentsThisWeek", newStudentsThisWeek);
        model.addAttribute("newStudentsThisMonth", newStudentsThisMonth);
        model.addAttribute("totalAlerts", totalAlerts);
        model.addAttribute("emptyCoursesAlert", emptyCoursesAlert);
        
        // Dữ liệu cho charts
        model.addAttribute("userActivityData", generateUserActivityData(students));
        model.addAttribute("userDistributionData", generateUserDistributionData(students, managers));
        
        return "test-dashboard";
    }
    
    // Helper methods để tạo dữ liệu cho charts
    private java.util.Map<String, Object> generateUserActivityData(List<User> students) {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        
        // Tạo dữ liệu cho 7 ngày gần nhất
        java.time.LocalDate today = java.time.LocalDate.now();
        java.util.List<String> labels = new java.util.ArrayList<>();
        java.util.List<Long> activeUsers = new java.util.ArrayList<>();
        java.util.List<Long> newRegistrations = new java.util.ArrayList<>();
        
        for (int i = 6; i >= 0; i--) {
            java.time.LocalDate date = today.minusDays(i);
            labels.add(date.format(java.time.format.DateTimeFormatter.ofPattern("MM/dd")));
            
            // Đếm active users (đăng ký trong 30 ngày gần nhất)
            long activeCount = students.stream()
                .filter(s -> s.getCreatedAt().isAfter(date.atStartOfDay()) && 
                           s.getCreatedAt().isBefore(date.plusDays(1).atStartOfDay()))
                .count();
            activeUsers.add(activeCount);
            
            // Đếm new registrations
            long newCount = students.stream()
                .filter(s -> s.getCreatedAt().isAfter(date.atStartOfDay()) && 
                           s.getCreatedAt().isBefore(date.plusDays(1).atStartOfDay()))
                .count();
            newRegistrations.add(newCount);
        }
        
        data.put("labels", labels);
        data.put("activeUsers", activeUsers);
        data.put("newRegistrations", newRegistrations);
        
        return data;
    }
    
    private java.util.Map<String, Object> generateUserDistributionData(List<User> students, List<User> managers) {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        
        // Tính toán phân bố người dùng
        long totalStudents = students.size();
        long totalManagers = managers.size();
        long totalUsers = totalStudents + totalManagers;
        
        if (totalUsers > 0) {
            double studentPercentage = (double) totalStudents / totalUsers * 100;
            double managerPercentage = (double) totalManagers / totalUsers * 100;
            
            data.put("studentPercentage", Math.round(studentPercentage * 100.0) / 100.0);
            data.put("managerPercentage", Math.round(managerPercentage * 100.0) / 100.0);
            data.put("totalUsers", totalUsers);
        } else {
            data.put("studentPercentage", 0.0);
            data.put("managerPercentage", 0.0);
            data.put("totalUsers", 0);
        }
        
        return data;
    }

    // Thống kê hệ thống
    @GetMapping("/admin/statistics")
    public String statistics(Model model, @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || currentUser.getRole() != User.Role.SYSTEM_ADMIN) {
            return "redirect:/login";
        }

        // Thống kê cơ bản
        List<User> allUsers = userService.findByRoleIn(List.of(User.Role.STUDENT, User.Role.STUDENT_MANAGER, User.Role.LESSON_MANAGER, User.Role.SYSTEM_ADMIN));
        List<Course> allCourses = courseService.getAllCourses();
        List<Lesson> allLessons = lessonService.getAllLessons();
        
        long totalUsers = allUsers.size();
        long totalCourses = allCourses.size();
        long totalLessons = allLessons.size();
        long activeUsers = allUsers.stream().filter(User::getIsActive).count();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalCourses", totalCourses);
        model.addAttribute("totalLessons", totalLessons);
        model.addAttribute("activeUsers", activeUsers);

        return "admin/statistics";
    }

    // Bảo mật hệ thống
    @GetMapping("/admin/security")
    public String security(Model model, @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || currentUser.getRole() != User.Role.SYSTEM_ADMIN) {
            return "redirect:/login";
        }

        model.addAttribute("currentUser", currentUser);
        return "admin/security";
    }

    // Quản lý bài tập
    @GetMapping("/exercises")
    public String exercises(Model model, @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || (currentUser.getRole() != User.Role.SYSTEM_ADMIN && currentUser.getRole() != User.Role.LESSON_MANAGER)) {
            return "redirect:/login";
        }

        model.addAttribute("currentUser", currentUser);
        return "admin/exercises";
    }

    @PostMapping("/exercises/create")
    @ResponseBody
    public ApiResponse<String> createExercise(@RequestBody java.util.Map<String, Object> request, 
                                           @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || (currentUser.getRole() != User.Role.SYSTEM_ADMIN && currentUser.getRole() != User.Role.LESSON_MANAGER)) {
            return new ApiResponse<>(false, "Unauthorized access", null, "Unauthorized");
        }

        try {
            // Validate required fields
            if (request.get("question") == null || request.get("type") == null || request.get("lessonId") == null) {
                return new ApiResponse<>(false, "Missing required fields", null, "Validation error");
            }

            // Here you would typically save to database
            // For now, return success response
            return new ApiResponse<>(true, "Exercise created successfully", "Exercise created", null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "An unexpected error occurred", null, e.getMessage());
        }
    }

    // Quản lý ngôn ngữ
    @GetMapping("/languages")
    public String languages(Model model, @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || (currentUser.getRole() != User.Role.SYSTEM_ADMIN && currentUser.getRole() != User.Role.LESSON_MANAGER)) {
            return "redirect:/login";
        }

        model.addAttribute("currentUser", currentUser);
        return "admin/languages";
    }
}