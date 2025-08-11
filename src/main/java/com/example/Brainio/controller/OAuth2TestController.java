package com.example.Brainio.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/oauth2")
@RequiredArgsConstructor
@Slf4j
public class OAuth2TestController {
    
    private final ClientRegistrationRepository clientRegistrationRepository;
    
    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;
    
    @Value("${spring.security.oauth2.client.registration.facebook.client-id}")
    private String facebookClientId;
    
    @Value("${app.base-url}")
    private String baseUrl;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkOAuth2Health() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check if OAuth2 is configured
            boolean googleConfigured = googleClientId != null && !googleClientId.isEmpty() && 
                                     !googleClientId.contains("placeholder");
            boolean facebookConfigured = facebookClientId != null && !facebookClientId.isEmpty() && 
                                       !facebookClientId.contains("placeholder");
            
            response.put("status", "success");
            response.put("googleConfigured", googleConfigured);
            response.put("facebookConfigured", facebookConfigured);
            response.put("baseUrl", baseUrl);
            
            // Check client registrations
            if (googleConfigured) {
                ClientRegistration googleReg = clientRegistrationRepository.findByRegistrationId("google");
                if (googleReg != null) {
                    response.put("googleRedirectUri", googleReg.getRedirectUri());
                    response.put("googleScopes", googleReg.getScopes());
                }
            }
            
            if (facebookConfigured) {
                ClientRegistration facebookReg = clientRegistrationRepository.findByRegistrationId("facebook");
                if (facebookReg != null) {
                    response.put("facebookRedirectUri", facebookReg.getRedirectUri());
                    response.put("facebookScopes", facebookReg.getScopes());
                }
            }
            
            log.info("OAuth2 health check completed: {}", response);
            
        } catch (Exception e) {
            log.error("Error checking OAuth2 health", e);
            response.put("status", "error");
            response.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getOAuth2Config() {
        Map<String, Object> config = new HashMap<>();
        
        config.put("googleClientId", googleClientId != null ? 
                   (googleClientId.length() > 10 ? googleClientId.substring(0, 10) + "..." : googleClientId) : "null");
        config.put("facebookClientId", facebookClientId != null ? 
                   (facebookClientId.length() > 10 ? facebookClientId.substring(0, 10) + "..." : facebookClientId) : "null");
        config.put("baseUrl", baseUrl);
        
        return ResponseEntity.ok(config);
    }
    
    @GetMapping("/endpoints")
    public ResponseEntity<Map<String, Object>> getOAuth2Endpoints() {
        Map<String, Object> endpoints = new HashMap<>();
        
        endpoints.put("googleAuthorization", "/oauth2/authorization/google");
        endpoints.put("facebookAuthorization", "/oauth2/authorization/facebook");
        endpoints.put("googleCallback", baseUrl + "/login/oauth2/code/google");
        endpoints.put("facebookCallback", baseUrl + "/login/oauth2/code/facebook");
        
        return ResponseEntity.ok(endpoints);
    }
}
