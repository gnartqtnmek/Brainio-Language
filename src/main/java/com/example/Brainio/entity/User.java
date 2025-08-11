package com.example.Brainio.entity;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    private String firstName;
    private String lastName;
    private String avatar;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Role role = Role.STUDENT;
    
    @Builder.Default
    private Integer totalPoints = 0;
    
    @Builder.Default
    private Integer currentStreak = 0;
    
    @Builder.Default
    private Integer maxStreak = 0;
    
    @Builder.Default
    private Integer level = 1; // Cấp độ người dùng
    
    @Builder.Default
    private Integer lessonsCompleted = 0; // Số bài học đã hoàn thành
    
    private LocalDateTime lastLoginDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    // Email verification fields
    @Column(nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;
    
    private String verificationToken;
    private LocalDateTime tokenExpiry;
    
    // OAuth2 fields
    private String provider; // "local", "google", "facebook"
    private String providerId; // OAuth2 provider user ID
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return isActive; // Cho phép đăng nhập ngay cả khi chưa xác nhận email
    }
    
    public enum Role {
        STUDENT,           // Người học - đăng ký tự do
        STUDENT_MANAGER,   // Quản lý người học - được tạo bởi SYSTEM_ADMIN
        LESSON_MANAGER,    // Quản lý bài học - được tạo bởi SYSTEM_ADMIN
        SYSTEM_ADMIN       // Quản lý hệ thống - tài khoản có sẵn
    }
} 