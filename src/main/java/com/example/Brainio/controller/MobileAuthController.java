package com.example.Brainio.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Brainio.dto.ApiResponse;
import com.example.Brainio.entity.User;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class MobileAuthController {
    
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            
            if (username == null || password == null) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Missing credentials", "Username and password are required")
                );
            }
            
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Get user details
            Optional<User> userOpt = userService.findByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("User not found", "Invalid credentials")
                );
            }
            
            User user = userOpt.get();
            
            // Check if user is active
            if (!user.getIsActive()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Account inactive", "Your account is not active. Please contact support.")
                );
            }
            
            // Check if email is verified for students
            if (user.getRole() == User.Role.STUDENT && !user.getEmailVerified()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Email not verified", "Please verify your email before logging in")
                );
            }
            
            // Generate simple token (in production, use JWT)
            String token = generateSimpleToken(user);
            
            // Prepare response data
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("email", user.getEmail());
            userData.put("firstName", user.getFirstName());
            userData.put("lastName", user.getLastName());
            userData.put("role", user.getRole().toString());
            userData.put("level", user.getLevel());
            userData.put("xp", user.getTotalPoints());
            userData.put("streak", user.getCurrentStreak());
            userData.put("totalLessons", user.getLessonsCompleted());
            userData.put("accuracy", 0); // Default value
            userData.put("totalXP", user.getTotalPoints());
            userData.put("longestStreak", user.getMaxStreak());
            userData.put("joinDate", user.getCreatedAt());
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", token);
            responseData.put("user", userData);
            
            log.info("User {} logged in successfully", username);
            
            return ResponseEntity.ok(ApiResponse.success(responseData, "Login successful"));
            
        } catch (Exception e) {
            log.error("Login error for user: {}", loginRequest.get("username"), e);
            return ResponseEntity.badRequest().body(
                ApiResponse.error("Authentication failed", "Invalid username or password")
            );
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(@RequestBody Map<String, String> registerRequest) {
        try {
            String username = registerRequest.get("username");
            String email = registerRequest.get("email");
            String password = registerRequest.get("password");
            String firstName = registerRequest.get("firstName");
            String lastName = registerRequest.get("lastName");
            
            if (username == null || email == null || password == null) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Missing required fields", "Username, email, and password are required")
                );
            }
            
            // Check if username already exists
            if (userService.findByUsername(username).isPresent()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Username already exists", "Please choose a different username")
                );
            }
            
            // Check if email already exists
            if (userService.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Email already exists", "This email is already registered")
                );
            }
            
            // Create new user
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setRole(User.Role.STUDENT);
            newUser.setIsActive(true);
            newUser.setEmailVerified(false);
            
            // Register user
            User savedUser = userService.registerUser(newUser);
            
            // Generate token for immediate login
            String token = generateSimpleToken(savedUser);
            
            // Prepare response data
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", savedUser.getId());
            userData.put("username", savedUser.getUsername());
            userData.put("email", savedUser.getEmail());
            userData.put("firstName", savedUser.getFirstName());
            userData.put("lastName", savedUser.getLastName());
            userData.put("role", savedUser.getRole().toString());
            userData.put("level", savedUser.getLevel());
            userData.put("xp", savedUser.getTotalPoints());
            userData.put("streak", savedUser.getCurrentStreak());
            userData.put("totalLessons", savedUser.getLessonsCompleted());
            userData.put("accuracy", 0); // Default value
            userData.put("totalXP", savedUser.getTotalPoints());
            userData.put("longestStreak", savedUser.getMaxStreak());
            userData.put("joinDate", savedUser.getCreatedAt());
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", token);
            responseData.put("user", userData);
            
            log.info("User {} registered successfully", username);
            
            return ResponseEntity.ok(ApiResponse.success(responseData, "Registration successful"));
            
        } catch (Exception e) {
            log.error("Registration error", e);
            return ResponseEntity.badRequest().body(
                ApiResponse.error("Registration failed", e.getMessage())
            );
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {
        try {
            // Clear security context
            SecurityContextHolder.clearContext();
            
            return ResponseEntity.ok(ApiResponse.success("Logged out successfully", "Logout successful"));
            
        } catch (Exception e) {
            log.error("Logout error", e);
            return ResponseEntity.ok(ApiResponse.success("Logged out", "Logout completed"));
        }
    }
    
    @PostMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(@RequestBody Map<String, Object> profileRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                            return ResponseEntity.status(401).body(
                ApiResponse.error("Unauthorized", "Please login to update your profile")
            );
            }
            
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                            return ResponseEntity.status(404).body(
                ApiResponse.error("User not found", "User not found")
            );
            }
            
            User user = userOpt.get();
            
            // Update allowed fields
            if (profileRequest.containsKey("firstName")) {
                user.setFirstName((String) profileRequest.get("firstName"));
            }
            if (profileRequest.containsKey("lastName")) {
                user.setLastName((String) profileRequest.get("lastName"));
            }
            if (profileRequest.containsKey("email")) {
                String newEmail = (String) profileRequest.get("email");
                if (!newEmail.equals(user.getEmail()) && userService.findByEmail(newEmail).isPresent()) {
                    return ResponseEntity.badRequest().body(
                        ApiResponse.error("Email already exists", "This email is already registered")
                    );
                }
                user.setEmail(newEmail);
                user.setEmailVerified(false); // Reset email verification
            }
            
            // Save updated user
            User updatedUser = userService.updateUserProfile(user.getId(), user);
            
            // Prepare response data
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", updatedUser.getId());
            userData.put("username", updatedUser.getUsername());
            userData.put("email", updatedUser.getEmail());
            userData.put("firstName", updatedUser.getFirstName());
            userData.put("lastName", updatedUser.getLastName());
            userData.put("role", updatedUser.getRole().toString());
            userData.put("level", updatedUser.getLevel());
            userData.put("xp", updatedUser.getTotalPoints());
            userData.put("streak", updatedUser.getCurrentStreak());
            userData.put("totalLessons", updatedUser.getLessonsCompleted());
            userData.put("accuracy", 0); // Default value
            userData.put("totalXP", updatedUser.getTotalPoints());
            userData.put("longestStreak", updatedUser.getMaxStreak());
            userData.put("joinDate", updatedUser.getCreatedAt());
            
            log.info("User {} updated profile successfully", username);
            
            return ResponseEntity.ok(ApiResponse.success(userData, "Profile updated successfully"));
            
        } catch (Exception e) {
            log.error("Profile update error", e);
            return ResponseEntity.badRequest().body(
                ApiResponse.error("Update failed", e.getMessage())
            );
        }
    }
    
    private String generateSimpleToken(User user) {
        // Simple token generation - in production, use JWT
        return "token_" + user.getId() + "_" + System.currentTimeMillis();
    }
}
