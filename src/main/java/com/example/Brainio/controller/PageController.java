package com.example.Brainio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PageController {
    
    @GetMapping("/about")
    public String about() {
        return "about";
    }
    
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
    
    @PostMapping("/contact/send")
    public String sendContact(@RequestParam String name,
                            @RequestParam String email,
                            @RequestParam String subject,
                            @RequestParam String type,
                            @RequestParam String message,
                            @RequestParam(required = false) String newsletter,
                            RedirectAttributes redirectAttributes) {
        try {
            // Log contact message for now (can be replaced with actual email service)
            System.out.println("Contact Form Submission:");
            System.out.println("Name: " + name);
            System.out.println("Email: " + email);
            System.out.println("Subject: " + subject);
            System.out.println("Type: " + type);
            System.out.println("Message: " + message);
            System.out.println("Newsletter: " + (newsletter != null ? "Yes" : "No"));
            
            redirectAttributes.addFlashAttribute("success", 
                "Cảm ơn bạn đã liên hệ! Chúng tôi sẽ phản hồi trong thời gian sớm nhất.");
            
            if (newsletter != null) {
                // Log newsletter subscription (can be replaced with database storage)
                System.out.println("Newsletter subscription for: " + email);
                redirectAttributes.addFlashAttribute("info", 
                    "Bạn đã được đăng ký nhận tin tức từ Brainio.");
            }
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Có lỗi xảy ra khi gửi tin nhắn. Vui lòng thử lại sau.");
        }
        
        return "redirect:/contact";
    }
    
    @GetMapping("/help")
    public String help() {
        return "user/help";
    }
    
    @GetMapping("/faq")
    public String faq() {
        return "faq";
    }
    
    @GetMapping("/privacy")
    public String privacy() {
        return "privacy";
    }
    
    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }
}
