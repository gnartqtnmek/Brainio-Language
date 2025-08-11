package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.example.Brainio.entity.User;
import com.example.Brainio.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        try {
            return processOAuth2User(userRequest, oauth2User);
        } catch (Exception ex) {
            log.error("Error processing OAuth2 user", ex);
            throw new OAuth2AuthenticationException("OAuth2 authentication failed");
        }
    }
    
    private OAuth2User processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oauth2User) {
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, attributes);
        
        if (userInfo.getEmail() == null || userInfo.getEmail().isEmpty()) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }
        
        Optional<User> userOptional = userRepository.findByEmail(userInfo.getEmail());
        User user;
        
        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Update existing user with OAuth2 info
            user = updateExistingUser(user, userInfo, registrationId);
        } else {
            // Create new user
            user = createNewUser(userInfo, registrationId);
        }
        
        return new CustomOAuth2User(oauth2User, user);
    }
    
    private User createNewUser(OAuth2UserInfo userInfo, String provider) {
        User user = new User();
        
        // Basic info
        user.setEmail(userInfo.getEmail());
        user.setFirstName(userInfo.getFirstName());
        user.setLastName(userInfo.getLastName());
        user.setAvatar(userInfo.getPicture());
        
        // OAuth2 specific
        user.setProvider(provider);
        user.setProviderId(userInfo.getId());
        
        // Generate username from email if not exists
        String baseUsername = userInfo.getEmail().split("@")[0];
        String username = generateUniqueUsername(baseUsername);
        user.setUsername(username);
        
        // Set random password (won't be used for OAuth2 login)
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        
        // Default settings
        user.setRole(User.Role.STUDENT);
        user.setTotalPoints(0);
        user.setCurrentStreak(0);
        user.setMaxStreak(0);
        user.setIsActive(true);
        user.setEmailVerified(true); // OAuth2 emails are considered verified
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    private User updateExistingUser(User existingUser, OAuth2UserInfo userInfo, String provider) {
        // Update OAuth2 info if it's a local account being linked
        if ("local".equals(existingUser.getProvider()) || existingUser.getProvider() == null) {
            existingUser.setProvider(provider);
            existingUser.setProviderId(userInfo.getId());
        }
        
        // Update profile info
        if (userInfo.getFirstName() != null && !userInfo.getFirstName().isEmpty()) {
            existingUser.setFirstName(userInfo.getFirstName());
        }
        if (userInfo.getLastName() != null && !userInfo.getLastName().isEmpty()) {
            existingUser.setLastName(userInfo.getLastName());
        }
        if (userInfo.getPicture() != null && !userInfo.getPicture().isEmpty()) {
            existingUser.setAvatar(userInfo.getPicture());
        }
        
        // Mark email as verified for OAuth2 users
        existingUser.setEmailVerified(true);
        existingUser.setLastLoginDate(LocalDateTime.now());
        existingUser.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(existingUser);
    }
    
    private String generateUniqueUsername(String baseUsername) {
        String username = baseUsername;
        int counter = 1;
        
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }
        
        return username;
    }
    
    // Inner classes for OAuth2 user info
    public static class OAuth2UserInfoFactory {
        public static OAuth2UserInfo getOAuth2UserInfo(String registrationId, Map<String, Object> attributes) {
            if ("google".equals(registrationId)) {
                return new GoogleOAuth2UserInfo(attributes);
            } else if ("facebook".equals(registrationId)) {
                return new FacebookOAuth2UserInfo(attributes);
            } else {
                throw new OAuth2AuthenticationException("Unsupported OAuth2 provider: " + registrationId);
            }
        }
    }
    
    public interface OAuth2UserInfo {
        String getId();
        String getEmail();
        String getFirstName();
        String getLastName();
        String getPicture();
    }
    
    public static class GoogleOAuth2UserInfo implements OAuth2UserInfo {
        private final Map<String, Object> attributes;
        
        public GoogleOAuth2UserInfo(Map<String, Object> attributes) {
            this.attributes = attributes;
        }
        
        @Override
        public String getId() {
            return (String) attributes.get("sub");
        }
        
        @Override
        public String getEmail() {
            return (String) attributes.get("email");
        }
        
        @Override
        public String getFirstName() {
            return (String) attributes.get("given_name");
        }
        
        @Override
        public String getLastName() {
            return (String) attributes.get("family_name");
        }
        
        @Override
        public String getPicture() {
            return (String) attributes.get("picture");
        }
    }
    
    public static class FacebookOAuth2UserInfo implements OAuth2UserInfo {
        private final Map<String, Object> attributes;
        
        public FacebookOAuth2UserInfo(Map<String, Object> attributes) {
            this.attributes = attributes;
        }
        
        @Override
        public String getId() {
            return (String) attributes.get("id");
        }
        
        @Override
        public String getEmail() {
            return (String) attributes.get("email");
        }
        
        @Override
        public String getFirstName() {
            String name = (String) attributes.get("name");
            if (name != null && name.contains(" ")) {
                return name.split(" ")[0];
            }
            return name;
        }
        
        @Override
        public String getLastName() {
            String name = (String) attributes.get("name");
            if (name != null && name.contains(" ")) {
                String[] parts = name.split(" ");
                if (parts.length > 1) {
                    return parts[parts.length - 1];
                }
            }
            return "";
        }
        
        @Override
        @SuppressWarnings("unchecked")
        public String getPicture() {
            Map<String, Object> picture = (Map<String, Object>) attributes.get("picture");
            if (picture != null) {
                Map<String, Object> data = (Map<String, Object>) picture.get("data");
                if (data != null) {
                    return (String) data.get("url");
                }
            }
            return null;
        }
    }
}
