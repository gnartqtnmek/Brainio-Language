package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.Brainio.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${app.base-url}")
    private String baseUrl;
    
    public void sendVerificationEmail(User user) {
        // Tạo token xác nhận
        String verificationToken = UUID.randomUUID().toString();
        LocalDateTime tokenExpiry = LocalDateTime.now().plusHours(24); // Token hết hạn sau 24h
        
        user.setVerificationToken(verificationToken);
        user.setTokenExpiry(tokenExpiry);
        
        // Tạo nội dung email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Xác nhận tài khoản Brainio");
        message.setText(createVerificationEmailContent(user, verificationToken));
        
        mailSender.send(message);
    }
    
    public void sendResendVerificationEmail(User user) {
        // Tạo token mới
        String verificationToken = UUID.randomUUID().toString();
        LocalDateTime tokenExpiry = LocalDateTime.now().plusHours(24);
        
        user.setVerificationToken(verificationToken);
        user.setTokenExpiry(tokenExpiry);
        
        // Tạo nội dung email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Gửi lại email xác nhận - Brainio");
        message.setText(createResendVerificationEmailContent(user, verificationToken));
        
        mailSender.send(message);
    }
    
    private String createVerificationEmailContent(User user, String token) {
        return String.format(
            "Xin chào %s %s,\n\n" +
            "Cảm ơn bạn đã đăng ký tài khoản tại Brainio!\n\n" +
            "Để hoàn tất quá trình đăng ký, vui lòng click vào link bên dưới để xác nhận email:\n\n" +
            "%s/verify-email?token=%s\n\n" +
            "Link này sẽ hết hạn sau 24 giờ.\n\n" +
            "Nếu bạn không thực hiện đăng ký tài khoản này, vui lòng bỏ qua email này.\n\n" +
            "Trân trọng,\n" +
            "Đội ngũ Brainio",
            user.getFirstName(), user.getLastName(), baseUrl, token
        );
    }
    
    private String createResendVerificationEmailContent(User user, String token) {
        return String.format(
            "Xin chào %s %s,\n\n" +
            "Bạn đã yêu cầu gửi lại email xác nhận cho tài khoản Brainio.\n\n" +
            "Vui lòng click vào link bên dưới để xác nhận email:\n\n" +
            "%s/verify-email?token=%s\n\n" +
            "Link này sẽ hết hạn sau 24 giờ.\n\n" +
            "Nếu bạn không yêu cầu gửi lại email này, vui lòng bỏ qua.\n\n" +
            "Trân trọng,\n" +
            "Đội ngũ Brainio",
            user.getFirstName(), user.getLastName(), baseUrl, token
        );
    }
} 