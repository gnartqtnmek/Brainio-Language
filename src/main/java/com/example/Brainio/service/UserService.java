package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.Brainio.entity.User;
import com.example.Brainio.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Loading user by username: {}", username);
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
            
            // Kiểm tra tài khoản có bị khóa không
            if (!user.getIsActive()) {
                log.warn("User {} is disabled", username);
                throw new UsernameNotFoundException("User is disabled: " + username);
            }
            
            log.info("User {} loaded successfully with role: {}", username, user.getRole());
            // Không kiểm tra email verification ở đây để cho phép đăng nhập
            // Email verification sẽ được kiểm tra trong authentication failure handler
            
            return user;
        } catch (Exception e) {
            log.error("Error loading user {}: {}", username, e.getMessage(), e);
            throw e;
        }
    }
    
    public User registerUser(User user) {
        // Kiểm tra username đã tồn tại
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại. Vui lòng chọn tên đăng nhập khác.");
        }
        
        // Kiểm tra email đã tồn tại
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng. Vui lòng sử dụng email khác hoặc đăng nhập.");
        }
        
        // Kiểm tra độ dài username
        if (user.getUsername().length() < 3) {
            throw new RuntimeException("Tên đăng nhập phải có ít nhất 3 ký tự.");
        }
        
        // Kiểm tra độ dài password
        if (user.getPassword().length() < 6) {
            throw new RuntimeException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        
        // Kiểm tra định dạng email
        if (!isValidEmail(user.getEmail())) {
            throw new RuntimeException("Email không hợp lệ. Vui lòng nhập email đúng định dạng.");
        }
        
        // Mã hóa password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.STUDENT);
        user.setTotalPoints(0);
        user.setCurrentStreak(0);
        user.setMaxStreak(0);
        user.setIsActive(true);
        user.setEmailVerified(false);
        
        // Lưu user
        User savedUser = userRepository.save(user);
        
        // Gửi email xác nhận
        try {
            emailService.sendVerificationEmail(savedUser);
        } catch (Exception e) {
            // Nếu gửi email thất bại, vẫn giữ user nhưng log lỗi
            System.err.println("Không thể gửi email xác nhận cho user " + savedUser.getUsername() + ": " + e.getMessage());
            // Không xóa user, chỉ log lỗi
        }
        
        return savedUser;
    }
    
    public User registerManager(User user) {
        // Kiểm tra username đã tồn tại
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại. Vui lòng chọn tên đăng nhập khác.");
        }
        
        // Kiểm tra email đã tồn tại
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng. Vui lòng sử dụng email khác hoặc đăng nhập.");
        }
        
        // Kiểm tra độ dài username
        if (user.getUsername().length() < 3) {
            throw new RuntimeException("Tên đăng nhập phải có ít nhất 3 ký tự.");
        }
        
        // Kiểm tra độ dài password
        if (user.getPassword().length() < 6) {
            throw new RuntimeException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        
        // Kiểm tra định dạng email
        if (!isValidEmail(user.getEmail())) {
            throw new RuntimeException("Email không hợp lệ. Vui lòng nhập email đúng định dạng.");
        }
        
        // Kiểm tra role hợp lệ
        if (user.getRole() != User.Role.STUDENT_MANAGER && user.getRole() != User.Role.LESSON_MANAGER) {
            throw new RuntimeException("Role không hợp lệ cho manager.");
        }
        
        // Mã hóa password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setTotalPoints(0);
        user.setCurrentStreak(0);
        user.setMaxStreak(0);
        user.setIsActive(true);
        user.setEmailVerified(true); // Manager không cần xác nhận email
        
        // Lưu user
        return userRepository.save(user);
    }
    
    public User verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Token xác nhận không hợp lệ."));
        
        // Kiểm tra token đã hết hạn chưa
        if (user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token xác nhận đã hết hạn. Vui lòng yêu cầu gửi lại email.");
        }
        
        // Xác nhận email
        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setTokenExpiry(null);
        
        return userRepository.save(user);
    }
    
    public void resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email không tồn tại trong hệ thống."));
        
        if (user.getEmailVerified()) {
            throw new RuntimeException("Email đã được xác nhận. Không cần gửi lại email xác nhận.");
        }
        
        try {
            emailService.sendResendVerificationEmail(user);
            userRepository.save(user);
        } catch (Exception e) {
            throw new RuntimeException("Không thể gửi email xác nhận. Vui lòng thử lại sau.");
        }
    }
    
    public User loginUser(String username, String password) {
        log.info("Attempting login for user: {}", username);
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Tên đăng nhập hoặc mật khẩu không đúng."));
            
            // Kiểm tra password
            if (!passwordEncoder.matches(password, user.getPassword())) {
                log.warn("Invalid password for user: {}", username);
                throw new RuntimeException("Tên đăng nhập hoặc mật khẩu không đúng.");
            }
            
            // Kiểm tra tài khoản có bị khóa không
            if (!user.getIsActive()) {
                log.warn("Login attempt for disabled user: {}", username);
                throw new RuntimeException("Tài khoản đã bị khóa. Vui lòng liên hệ admin.");
            }
            
            log.info("User {} logged in successfully", username);
            // Không kiểm tra email verification ở đây để cho phép đăng nhập
            // Email verification sẽ được kiểm tra trong authentication failure handler
            
            // Cập nhật thời gian đăng nhập cuối
            user.setLastLoginDate(LocalDateTime.now());
            userRepository.save(user);
            
            return user;
        } catch (Exception e) {
            log.error("Error during login for user {}: {}", username, e.getMessage(), e);
            throw e;
        }
    }
    
    public User updateUserProfile(Long userId, User updatedUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setFirstName(updatedUser.getFirstName());
        user.setLastName(updatedUser.getLastName());
        user.setAvatar(updatedUser.getAvatar());
        
        return userRepository.save(user);
    }
    
    public void updateUserPoints(Long userId, Integer points) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setTotalPoints(user.getTotalPoints() + points);
        userRepository.save(user);
    }
    
    public void updateUserStreak(Long userId, boolean completedToday) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (completedToday) {
            user.setCurrentStreak(user.getCurrentStreak() + 1);
            if (user.getCurrentStreak() > user.getMaxStreak()) {
                user.setMaxStreak(user.getCurrentStreak());
            }
        } else {
            user.setCurrentStreak(0);
        }
        
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
    }
    
    public void updateUserLevel(Long userId, Integer newLevel) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setLevel(newLevel);
        userRepository.save(user);
        log.info("Updated user {} level to {}", user.getUsername(), newLevel);
    }
    
    public void updateUserLessonsCompleted(Long userId, Integer lessonsCompleted) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setLessonsCompleted(lessonsCompleted);
        userRepository.save(user);
        log.info("Updated user {} lessons completed to {}", user.getUsername(), lessonsCompleted);
    }
    
    public void incrementUserLessonsCompleted(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setLessonsCompleted(user.getLessonsCompleted() + 1);
        userRepository.save(user);
        log.info("Incremented user {} lessons completed to {}", user.getUsername(), user.getLessonsCompleted());
    }
    
    public List<User> getTopUsersByPoints() {
        return userRepository.findTopUsersByPoints();
    }
    
    public List<User> getTopUsersByStreak() {
        return userRepository.findTopUsersByStreak();
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public List<User> findByRole(User.Role role) {
        return userRepository.findByRole(role);
    }
    
    public List<User> findByRoleIn(List<User.Role> roles) {
        return userRepository.findByRoleIn(roles);
    }
    
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.delete(user);
    }
    
    public void activateUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản: " + username));
        
        user.setIsActive(true);
        user.setEmailVerified(true);
        userRepository.save(user);
    }
    
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
} 