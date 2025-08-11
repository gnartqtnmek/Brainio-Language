package com.example.Brainio.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.Brainio.entity.User;
import com.example.Brainio.service.CustomOAuth2User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
        
        User user;
        
        // Handle both regular User and OAuth2 User
        if (authentication.getPrincipal() instanceof CustomOAuth2User) {
            CustomOAuth2User oauth2User = (CustomOAuth2User) authentication.getPrincipal();
            user = oauth2User.getUser();
        } else {
            user = (User) authentication.getPrincipal();
        }
        
        // Chuyển hướng dựa trên role
        if (user.getRole() == User.Role.SYSTEM_ADMIN || 
            user.getRole() == User.Role.STUDENT_MANAGER || 
            user.getRole() == User.Role.LESSON_MANAGER) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/dashboard");
        }
    }
} 