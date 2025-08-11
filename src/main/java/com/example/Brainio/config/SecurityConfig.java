package com.example.Brainio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.example.Brainio.entity.User;
import com.example.Brainio.service.CustomOAuth2UserService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final CustomAuthenticationSuccessHandler authenticationSuccessHandler;
    private final CustomOAuth2UserService customOAuth2UserService;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, UserService userService) throws Exception {
        http
            .cors(cors -> cors.and()) // CORS được xử lý bởi CorsConfig
            .csrf(csrf -> csrf.disable()) // Tạm thời disable CSRF để test
            .userDetailsService(userService) // Thêm dòng này để chỉ định UserDetailsService
            .authorizeHttpRequests(authz -> authz
                // Public access
                .requestMatchers("/", "/home", "/register", "/login", "/activate-account", "/admin/activate-user", "/api/activate", "/api/check-user", "/debug/user", "/test", "/simple-test", "/verify-email", "/css/**", "/js/**", "/image/**", "/images/**", "/h2-console/**", "/test/**").permitAll()
                
                // Public API access - Cho phép truy cập công khai
                .requestMatchers("/api/languages", "/api/courses", "/api/stats", "/api/search", "/api/oauth2/**", "/api/auth/**", "/api/mobile/**").permitAll()
                
                // Student access (người học)
                .requestMatchers("/dashboard").hasRole("STUDENT")
                
                // Course and lesson viewing (public access)
                .requestMatchers("/courses/**", "/lessons/**").permitAll()
                
                // Profile access for all authenticated users
                .requestMatchers("/profile").authenticated()
                
                // Admin dashboard access
                .requestMatchers("/admin/dashboard").hasAnyRole("SYSTEM_ADMIN", "STUDENT_MANAGER", "LESSON_MANAGER")
                
                // Student Manager access (quản lý người học)
                .requestMatchers("/admin/accounts/**", "/admin/users/**").hasAnyRole("STUDENT_MANAGER", "SYSTEM_ADMIN")
                
                // Lesson Manager access (quản lý bài học)
                .requestMatchers("/admin/courses/**", "/admin/lessons/**", "/admin/exercises/**").hasAnyRole("LESSON_MANAGER", "SYSTEM_ADMIN")
                
                // System Admin access (quản lý hệ thống)
                .requestMatchers("/admin/system/**", "/admin/roles/**", "/admin/managers/**").hasRole("SYSTEM_ADMIN")
                
                // Authenticated API access - Các API khác cần xác thực
                .requestMatchers("/api/**").authenticated()
                
                // Any authenticated user
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(authenticationSuccessHandler)
                .failureHandler((request, response, exception) -> {
                    String username = request.getParameter("username");
                    if (username != null) {
                        try {
                            User user = userService.findByUsername(username).orElse(null);
                            if (user != null && !user.getEmailVerified() && user.getRole() == User.Role.STUDENT) {
                                response.sendRedirect("/login?error=unverified&username=" + username);
                                return;
                            }
                        } catch (Exception e) {
                            // Ignore exception
                        }
                    }
                    response.sendRedirect("/login?error=true&username=" + (username != null ? username : ""));
                })
                .permitAll()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .successHandler(authenticationSuccessHandler)
                .failureUrl("/login?error=oauth2")
                .authorizationEndpoint(auth -> auth
                    .baseUri("/oauth2/authorization")
                )
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.disable())
            );
        
        return http.build();
    }
    
    // CORS configuration được xử lý bởi CorsConfig.java
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
} 