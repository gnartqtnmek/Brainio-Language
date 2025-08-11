package com.example.Brainio.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.Brainio.entity.User;
import com.example.Brainio.service.AchievementService;
import com.example.Brainio.service.DailyChallengeService;
import com.example.Brainio.service.ProgressService;
import com.example.Brainio.service.StoryService;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class FeatureController {
    
    private final UserService userService;
    private final AchievementService achievementService;
    private final DailyChallengeService dailyChallengeService;
    private final StoryService storyService;
    private final ProgressService progressService;
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.findByUsername(username).orElse(null);
    }
    
    @GetMapping("/achievements")
    public String achievements(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        return "achievements";
    }
    
    @GetMapping("/daily-challenges")
    public String dailyChallenges(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        model.addAttribute("currentStreak", user.getCurrentStreak());
        return "daily-challenges";
    }
    
    @GetMapping("/stories")
    public String stories(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        return "stories";
    }
    
    @GetMapping("/stories/{storyId}")
    public String storyDetail(@PathVariable Long storyId, Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            // Get story details
            var story = storyService.getStoryById(storyId);
            if (story.isEmpty()) {
                return "redirect:/stories";
            }
            
            // Get user's progress for this story
            var progress = storyService.getUserStoryProgress(user, story.get());
            
            model.addAttribute("user", user);
            model.addAttribute("story", story.get());
            model.addAttribute("progress", progress.orElse(null));
            
            return "story-detail";
        } catch (Exception e) {
            return "redirect:/stories";
        }
    }
    
    @GetMapping("/user-profile")
    public String userProfile(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        model.addAttribute("progress", progressService.getRecentProgress(user));
        model.addAttribute("completedLessons", progressService.getCompletedLessonsCount(user));
        model.addAttribute("masteredLessons", progressService.getMasteredLessonsCount(user));
        
        return "profile";
    }
    
    @GetMapping("/search")
    public String search(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        return "search";
    }
    
    @GetMapping("/advanced-features")
    public String advancedFeatures(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        return "advanced-features";
    }
    
    @GetMapping("/oauth2-test")
    public String oauth2Test(Model model) {
        User user = getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        // Chỉ cho phép SYSTEM_ADMIN truy cập
        if (user.getRole() != User.Role.SYSTEM_ADMIN) {
            return "redirect:/dashboard";
        }
        
        model.addAttribute("user", user);
        return "admin/oauth2-test";
    }
}
