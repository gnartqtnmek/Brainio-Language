package com.example.Brainio.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Brainio.dto.ApiResponse;
import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.ClubMembership;
import com.example.Brainio.entity.Friendship;
import com.example.Brainio.entity.Language;

import com.example.Brainio.entity.LeagueParticipation;

import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserActivity;
import com.example.Brainio.repository.ClubRepository;
import com.example.Brainio.repository.LanguageRepository;
import com.example.Brainio.repository.UserRepository;
import com.example.Brainio.service.ClubService;
import com.example.Brainio.service.LeagueService;
import com.example.Brainio.service.NotificationService;
import com.example.Brainio.service.SocialService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/social")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SocialApiController {
    
    private final SocialService socialService;
    private final ClubService clubService;
    private final LeagueService leagueService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final LanguageRepository languageRepository;
    private final ClubRepository clubRepository;
    
    // ========== FRIENDS ENDPOINTS ==========
    
    @GetMapping("/friends")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFriends() {
        User user = getCurrentUser();
        
        Map<String, Object> data = new HashMap<>();
        data.put("friends", socialService.getFriends(user));
        data.put("friendCount", socialService.getFriendCount(user));
        data.put("pendingRequests", socialService.getPendingRequests(user));
        data.put("sentRequests", socialService.getSentRequests(user));
        data.put("suggestedFriends", socialService.getSuggestedFriends(user));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Friends retrieved successfully"));
    }
    
    @PostMapping("/friends/request")
    public ResponseEntity<ApiResponse<Friendship>> sendFriendRequest(@RequestBody Map<String, Object> request) {
        User user = getCurrentUser();
        Long friendId = Long.valueOf(request.get("friendId").toString());
        String message = (String) request.get("message");
        
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Friendship friendship = socialService.sendFriendRequest(user, friend, message);
        
        return ResponseEntity.ok(ApiResponse.success(friendship, "Friend request sent successfully"));
    }
    
    @PostMapping("/friends/accept/{friendshipId}")
    public ResponseEntity<ApiResponse<Friendship>> acceptFriendRequest(@PathVariable Long friendshipId) {
        User user = getCurrentUser();
        Friendship friendship = socialService.acceptFriendRequest(user, friendshipId);
        
        return ResponseEntity.ok(ApiResponse.success(friendship, "Friend request accepted"));
    }
    
    @PostMapping("/friends/decline/{friendshipId}")
    public ResponseEntity<ApiResponse<Void>> declineFriendRequest(@PathVariable Long friendshipId) {
        User user = getCurrentUser();
        socialService.declineFriendRequest(user, friendshipId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Friend request declined"));
    }
    
    @DeleteMapping("/friends/{friendId}")
    public ResponseEntity<ApiResponse<Void>> removeFriend(@PathVariable Long friendId) {
        User user = getCurrentUser();
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        socialService.removeFriend(user, friend);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Friend removed successfully"));
    }
    
    @PostMapping("/friends/block/{userId}")
    public ResponseEntity<ApiResponse<Void>> blockUser(@PathVariable Long userId) {
        User user = getCurrentUser();
        User userToBlock = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        socialService.blockUser(user, userToBlock);
        
        return ResponseEntity.ok(ApiResponse.success(null, "User blocked successfully"));
    }
    
    @GetMapping("/friends/mutual/{userId}")
    public ResponseEntity<ApiResponse<List<User>>> getMutualFriends(@PathVariable Long userId) {
        User user = getCurrentUser();
        User otherUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<User> mutualFriends = socialService.getMutualFriends(user, otherUser);
        
        return ResponseEntity.ok(ApiResponse.success(mutualFriends, "Mutual friends retrieved"));
    }
    
    @GetMapping("/friends/status/{userId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFriendshipStatus(@PathVariable Long userId) {
        User user = getCurrentUser();
        User otherUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        SocialService.FriendshipStatus status = socialService.getFriendshipStatus(user, otherUser);
        
        Map<String, Object> data = new HashMap<>();
        data.put("status", status);
        data.put("areFriends", socialService.areFriends(user, otherUser));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Friendship status retrieved"));
    }
    
    // ========== ACTIVITY FEED ENDPOINTS ==========
    
    @GetMapping("/activity")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getActivityFeed(
            @RequestParam(defaultValue = "24") int hours) {
        User user = getCurrentUser();
        
        Map<String, Object> data = new HashMap<>();
        data.put("userActivities", socialService.getUserActivities(user));
        data.put("friendsActivities", socialService.getRecentFriendsActivities(user, hours));
        data.put("todaysActivities", socialService.getTodaysActivities(user));
        data.put("popularActivities", socialService.getPopularActivities());
        
        return ResponseEntity.ok(ApiResponse.success(data, "Activity feed retrieved"));
    }
    
    @GetMapping("/activity/user")
    public ResponseEntity<ApiResponse<List<UserActivity>>> getUserActivities() {
        User user = getCurrentUser();
        List<UserActivity> activities = socialService.getUserActivities(user);
        
        return ResponseEntity.ok(ApiResponse.success(activities, "User activities retrieved"));
    }
    
    @GetMapping("/activity/friends")
    public ResponseEntity<ApiResponse<List<UserActivity>>> getFriendsActivities(
            @RequestParam(defaultValue = "24") int hours) {
        User user = getCurrentUser();
        List<UserActivity> activities = socialService.getRecentFriendsActivities(user, hours);
        
        return ResponseEntity.ok(ApiResponse.success(activities, "Friends activities retrieved"));
    }
    
    // ========== CLUBS ENDPOINTS ==========
    
    @GetMapping("/clubs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getClubs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long languageId) {
        
        Map<String, Object> data = new HashMap<>();
        
        if (search != null && !search.trim().isEmpty()) {
            data.put("clubs", clubService.searchClubs(search));
        } else if (type != null) {
            data.put("clubs", clubService.getClubsByType(Club.ClubType.valueOf(type.toUpperCase())));
        } else if (languageId != null) {
            Language language = languageRepository.findById(languageId)
                    .orElseThrow(() -> new RuntimeException("Language not found"));
            data.put("clubs", clubService.getClubsByLanguage(language));
        } else {
            data.put("clubs", clubService.getAllClubs());
        }
        
        data.put("popularClubs", clubService.getPopularClubs());
        data.put("clubTypes", Club.ClubType.values());
        
        return ResponseEntity.ok(ApiResponse.success(data, "Clubs retrieved successfully"));
    }
    
    @GetMapping("/clubs/joinable")
    public ResponseEntity<ApiResponse<List<Club>>> getJoinableClubs() {
        User user = getCurrentUser();
        List<Club> clubs = clubService.getJoinableClubs(user);
        
        return ResponseEntity.ok(ApiResponse.success(clubs, "Joinable clubs retrieved"));
    }
    
    @GetMapping("/clubs/my")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserClubs() {
        User user = getCurrentUser();
        
        Map<String, Object> data = new HashMap<>();
        data.put("clubs", clubService.getUserClubs(user));
        data.put("memberships", clubService.getUserMemberships(user));
        
        return ResponseEntity.ok(ApiResponse.success(data, "User clubs retrieved"));
    }
    
    @GetMapping("/clubs/recommended")
    public ResponseEntity<ApiResponse<List<Club>>> getRecommendedClubs(@RequestParam(required = false) Long languageId) {
        User user = getCurrentUser();
        Language language = null;
        
        if (languageId != null) {
            language = languageRepository.findById(languageId).orElse(null);
        }
        
        List<Club> clubs = clubService.getRecommendedClubs(user, language);
        
        return ResponseEntity.ok(ApiResponse.success(clubs, "Recommended clubs retrieved"));
    }
    
    @PostMapping("/clubs")
    public ResponseEntity<ApiResponse<Club>> createClub(@RequestBody Map<String, Object> request) {
        User user = getCurrentUser();
        
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        Long languageId = request.get("languageId") != null ? Long.valueOf(request.get("languageId").toString()) : null;
        String typeStr = (String) request.get("type");
        String privacyStr = (String) request.get("privacy");
        Integer maxMembers = request.get("maxMembers") != null ? Integer.valueOf(request.get("maxMembers").toString()) : 50;
        Integer weeklyGoal = request.get("weeklyGoal") != null ? Integer.valueOf(request.get("weeklyGoal").toString()) : 1000;
        
        Language language = languageId != null ? languageRepository.findById(languageId).orElse(null) : null;
        Club.ClubType type = typeStr != null ? Club.ClubType.valueOf(typeStr.toUpperCase()) : Club.ClubType.STUDY_GROUP;
        Club.ClubPrivacy privacy = privacyStr != null ? Club.ClubPrivacy.valueOf(privacyStr.toUpperCase()) : Club.ClubPrivacy.PUBLIC;
        
        Club club = clubService.createClub(user, name, description, language, type, privacy, maxMembers, weeklyGoal);
        
        return ResponseEntity.ok(ApiResponse.success(club, "Club created successfully"));
    }
    
    @PostMapping("/clubs/{clubId}/join")
    public ResponseEntity<ApiResponse<ClubMembership>> joinClub(@PathVariable Long clubId, 
                                                               @RequestBody Map<String, String> request) {
        User user = getCurrentUser();
        String message = request.get("message");
        
        ClubMembership membership = clubService.joinClub(user, clubId, message);
        
        return ResponseEntity.ok(ApiResponse.success(membership, "Club join request sent"));
    }
    
    @PostMapping("/clubs/{clubId}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveClub(@PathVariable Long clubId) {
        User user = getCurrentUser();
        clubService.leaveClub(user, clubId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Left club successfully"));
    }
    
    @GetMapping("/clubs/{clubId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getClubDetails(@PathVariable Long clubId) {
        User user = getCurrentUser();
        // We need to get club through service to avoid exposing repository
        // For now, let's create a getClubById method in ClubService
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        
        Map<String, Object> data = new HashMap<>();
        data.put("club", club);
        data.put("members", clubService.getClubMembers(club));
        data.put("topContributors", clubService.getTopContributors(club));
        data.put("weeklyTopContributors", clubService.getWeeklyTopContributors(club));
        data.put("isMember", clubService.isClubMember(user, club));
        data.put("canManage", clubService.canManageClub(user, club));
        data.put("statistics", clubService.getClubStatistics(club));
        
        if (clubService.canManageClub(user, club)) {
            data.put("pendingRequests", clubService.getPendingRequests(club));
        }
        
        return ResponseEntity.ok(ApiResponse.success(data, "Club details retrieved"));
    }
    
    @PostMapping("/clubs/memberships/{membershipId}/approve")
    public ResponseEntity<ApiResponse<Void>> approveMembership(@PathVariable Long membershipId) {
        User user = getCurrentUser();
        clubService.approveMembership(user, membershipId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Membership approved"));
    }
    
    // ========== LEAGUES ENDPOINTS ==========
    
    @GetMapping("/leagues")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLeagues() {
        User user = getCurrentUser();
        
        Map<String, Object> data = new HashMap<>();
        data.put("allLeagues", leagueService.getAllLeagues());
        data.put("userCurrentLeague", leagueService.getUserCurrentLeague(user).orElse(null));
        data.put("userStatistics", leagueService.getLeagueStatistics(user));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Leagues retrieved successfully"));
    }
    
    @GetMapping("/leagues/current")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentLeague() {
        User user = getCurrentUser();
        Optional<LeagueParticipation> participation = leagueService.getUserCurrentLeague(user);
        
        if (participation.isEmpty()) {
            // Auto-join user to appropriate league
            LeagueParticipation newParticipation = leagueService.joinUserToLeague(user);
            participation = Optional.of(newParticipation);
        }
        
        LeagueParticipation p = participation.get();
        
        Map<String, Object> data = new HashMap<>();
        data.put("participation", p);
        data.put("league", p.getLeague());
        data.put("leaderboard", leagueService.getLeagueLeaderboard(p.getLeague()));
        data.put("userRank", leagueService.getUserRankInCurrentLeague(user));
        data.put("nearbyUsers", leagueService.getUsersNearRank(user, 3));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Current league retrieved"));
    }
    
    @GetMapping("/leagues/leaderboard")
    public ResponseEntity<ApiResponse<List<LeagueParticipation>>> getLeagueLeaderboard() {
        User user = getCurrentUser();
        Optional<LeagueParticipation> participation = leagueService.getUserCurrentLeague(user);
        
        if (participation.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.success(List.of(), "User not in a league"));
        }
        
        List<LeagueParticipation> leaderboard = leagueService.getLeagueLeaderboard(participation.get().getLeague());
        
        return ResponseEntity.ok(ApiResponse.success(leaderboard, "Leaderboard retrieved"));
    }
    
    @GetMapping("/leagues/history")
    public ResponseEntity<ApiResponse<List<LeagueParticipation>>> getLeagueHistory() {
        User user = getCurrentUser();
        List<LeagueParticipation> history = leagueService.getUserLeagueHistory(user);
        
        return ResponseEntity.ok(ApiResponse.success(history, "League history retrieved"));
    }
    
    // ========== NOTIFICATIONS ENDPOINTS ==========
    
    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNotifications() {
        User user = getCurrentUser();
        
        Map<String, Object> data = new HashMap<>();
        data.put("notifications", notificationService.getUserNotifications(user));
        data.put("unreadNotifications", notificationService.getUnreadNotifications(user));
        data.put("actionableNotifications", notificationService.getActionableNotifications(user));
        data.put("unreadCount", notificationService.getUnreadCount(user));
        data.put("actionableCount", notificationService.getActionableCount(user));
        data.put("statistics", notificationService.getUserNotificationStatistics(user));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Notifications retrieved"));
    }
    
    @PostMapping("/notifications/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markNotificationAsRead(@PathVariable Long notificationId) {
        User user = getCurrentUser();
        notificationService.markAsRead(notificationId, user);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Notification marked as read"));
    }
    
    @PostMapping("/notifications/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllNotificationsAsRead() {
        User user = getCurrentUser();
        notificationService.markAllAsRead(user);
        
        return ResponseEntity.ok(ApiResponse.success(null, "All notifications marked as read"));
    }
    
    @GetMapping("/notifications/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount() {
        User user = getCurrentUser();
        
        Map<String, Long> data = new HashMap<>();
        data.put("unreadCount", notificationService.getUnreadCount(user));
        data.put("actionableCount", notificationService.getActionableCount(user));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Unread count retrieved"));
    }
    
    // ========== SOCIAL STATISTICS ENDPOINTS ==========
    
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSocialStatistics() {
        User user = getCurrentUser();
        
        Map<String, Object> data = new HashMap<>();
        data.put("socialStats", socialService.getUserSocialStatistics(user));
        data.put("leagueStats", leagueService.getLeagueStatistics(user));
        data.put("notificationStats", notificationService.getUserNotificationStatistics(user));
        
        return ResponseEntity.ok(ApiResponse.success(data, "Social statistics retrieved"));
    }
    
    @GetMapping("/leaderboards")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLeaderboards() {
        Map<String, Object> data = new HashMap<>();
        data.put("topSocialUsers", socialService.getTopSocialUsers());
        data.put("popularActivities", socialService.getPopularActivities());
        // Add more leaderboards as needed
        
        return ResponseEntity.ok(ApiResponse.success(data, "Leaderboards retrieved"));
    }
    
    // ========== HELPER METHODS ==========
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
