package com.example.Brainio.controller;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.Brainio.entity.User;
import com.example.Brainio.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                           @RequestParam(required = false) String username,
                           RedirectAttributes redirectAttributes) {
        if (error != null) {
            // Kiểm tra nếu user tồn tại nhưng email chưa xác thực
            if (username != null) {
                try {
                    User user = userService.findByUsername(username).orElse(null);
                    if (user != null && !user.getEmailVerified() && user.getRole() == User.Role.STUDENT) {
                        redirectAttributes.addFlashAttribute("unverifiedEmail", user.getEmail());
                        if ("unverified".equals(error)) {
                            redirectAttributes.addFlashAttribute("error", "Email chưa được xác thực. Vui lòng kiểm tra email và click vào link xác nhận.");
                        } else {
                            redirectAttributes.addFlashAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
                        }
                    } else {
                        redirectAttributes.addFlashAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
                    }
                } catch (Exception e) {
                    redirectAttributes.addFlashAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
            }
        }
        return "auth/login";
    }
    
    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String register(@RequestParam String username,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         @RequestParam String firstName,
                         @RequestParam String lastName,
                         RedirectAttributes redirectAttributes) {
        try {
            // Kiểm tra mật khẩu xác nhận
            if (!password.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu xác nhận không khớp!");
                return "redirect:/register";
            }
            
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(password);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(User.Role.STUDENT); // Mặc định là người học
            user.setIsActive(true);
            
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", 
                "Đăng ký thành công! Vui lòng kiểm tra email và click vào link xác nhận để hoàn tất quá trình đăng ký.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }


    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam String token, RedirectAttributes redirectAttributes) {
        try {
            userService.verifyEmail(token);
            redirectAttributes.addFlashAttribute("success", 
                "Email đã được xác nhận thành công! Bây giờ bạn có thể đăng nhập.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }
    
    @PostMapping("/resend-verification")
    public String resendVerification(@RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
            userService.resendVerificationEmail(email);
            redirectAttributes.addFlashAttribute("success", 
                "Email xác nhận đã được gửi lại. Vui lòng kiểm tra hộp thư.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }
    
    @GetMapping("/logout")
    public String logout() {
        SecurityContextHolder.clearContext();
        return "redirect:/login";
    }
    
    @GetMapping("/activate-account")
    public String activateAccount(@RequestParam String username, RedirectAttributes redirectAttributes) {
        try {
            userService.activateUser(username);
            redirectAttributes.addFlashAttribute("success", 
                "Tài khoản " + username + " đã được kích hoạt thành công! Bây giờ bạn có thể đăng nhập.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }
    
    @GetMapping("/admin/activate-user")
    public String adminActivateUser(@RequestParam String username, RedirectAttributes redirectAttributes) {
        try {
            userService.activateUser(username);
            return "redirect:/admin/accounts?success=activated&username=" + username;
        } catch (Exception e) {
            return "redirect:/admin/accounts?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/api/activate")
    public String apiActivate(@RequestParam String username) {
        try {
            userService.activateUser(username);
            return "Tài khoản " + username + " đã được kích hoạt thành công!";
        } catch (Exception e) {
            return "Lỗi: " + e.getMessage();
        }
    }
    
    @GetMapping("/api/check-user")
    public String checkUser(@RequestParam String username) {
        try {
            User user = userService.findByUsername(username).orElse(null);
            if (user == null) {
                return "Không tìm thấy tài khoản: " + username;
            }
            return "Tài khoản: " + username + 
                   ", Active: " + user.getIsActive() + 
                   ", EmailVerified: " + user.getEmailVerified() + 
                   ", Role: " + user.getRole();
        } catch (Exception e) {
            return "Lỗi: " + e.getMessage();
        }
    }
    
    @GetMapping("/simple-test")
    public String simpleTest() {
        return "Simple test working!";
    }
    
    @GetMapping("/debug/user")
    public String debugUser(@RequestParam String username) {
        try {
            User user = userService.findByUsername(username).orElse(null);
            if (user == null) {
                return "Không tìm thấy user: " + username;
            }
            
            return String.format("User: %s, Active: %s, EmailVerified: %s, Role: %s, Enabled: %s", 
                username, user.getIsActive(), user.getEmailVerified(), user.getRole(), user.isEnabled());
        } catch (Exception e) {
            return "Lỗi: " + e.getMessage();
        }
    }
} 