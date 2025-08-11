package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Friendship;
import com.example.Brainio.entity.User;
import com.example.Brainio.entity.UserActivity;
import com.example.Brainio.repository.FriendshipRepository;
import com.example.Brainio.repository.UserActivityRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocialService {
    
    private final FriendshipRepository friendshipRepository;
    private final UserActivityRepository userActivityRepository;
    private final NotificationService notificationService;
    private final AchievementService achievementService;
    
    // ========== FRIENDSHIP MANAGEMENT ==========
    
    @Transactional
    public Friendship sendFriendRequest(User user, User friend, String message) {
        // Check if friendship already exists
        if (friendshipRepository.friendshipExists(user, friend)) {
            throw new RuntimeException("Friendship already exists or request already sent");
        }
        
        // Check if user is trying to add themselves
        if (user.getId().equals(friend.getId())) {
            throw new RuntimeException("Cannot send friend request to yourself");
        }
        
        Friendship friendship = Friendship.builder()
                .user(user)
                .friend(friend)
                .status(Friendship.FriendshipStatus.PENDING)
                .message(message)
                .build();
        
        Friendship saved = friendshipRepository.save(friendship);
        
        // Send notification to friend
        notificationService.sendFriendRequestNotification(friend, user, saved);
        
        // Log activity
        logActivity(user, UserActivity.ActivityType.FRIEND_ADDED, 
                   "Sent friend request to " + friend.getFirstName(), null, null, null, 0);
        
        log.info("Friend request sent: {} -> {}", user.getUsername(), friend.getUsername());
        return saved;
    }
    
    @Transactional
    public Friendship acceptFriendRequest(User user, Long friendshipId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));
        
        // Verify user is the recipient
        if (!friendship.getFriend().getId().equals(user.getId())) {
            throw new RuntimeException("You can only accept friend requests sent to you");
        }
        
        // Verify status is pending
        if (friendship.getStatus() != Friendship.FriendshipStatus.PENDING) {
            throw new RuntimeException("Friend request is not pending");
        }
        
        friendship.accept();
        Friendship saved = friendshipRepository.save(friendship);
        
        // Send notification to requester
        notificationService.sendFriendAcceptedNotification(friendship.getUser(), user);
        
        // Log activities for both users
        logActivity(user, UserActivity.ActivityType.FRIEND_ADDED, 
                   "Accepted friend request from " + friendship.getUser().getFirstName(), null, null, null, 10);
        logActivity(friendship.getUser(), UserActivity.ActivityType.FRIEND_ADDED, 
                   "Became friends with " + user.getFirstName(), null, null, null, 10);
        
        // Check friend-related achievements
        achievementService.checkAndUnlockAchievements(user, AchievementService.AchievementTrigger.FRIEND_ADDED);
        achievementService.checkAndUnlockAchievements(friendship.getUser(), AchievementService.AchievementTrigger.FRIEND_ADDED);
        
        log.info("Friend request accepted: {} <-> {}", friendship.getUser().getUsername(), user.getUsername());
        return saved;
    }
    
    @Transactional
    public void declineFriendRequest(User user, Long friendshipId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));
        
        // Verify user is the recipient
        if (!friendship.getFriend().getId().equals(user.getId())) {
            throw new RuntimeException("You can only decline friend requests sent to you");
        }
        
        friendship.decline();
        friendshipRepository.save(friendship);
        
        log.info("Friend request declined: {} declined {}", user.getUsername(), friendship.getUser().getUsername());
    }
    
    @Transactional
    public void removeFriend(User user, User friend) {
        Optional<Friendship> friendship = friendshipRepository.findFriendshipBetween(user, friend);
        
        if (friendship.isEmpty() || !friendship.get().isActive()) {
            throw new RuntimeException("No active friendship found");
        }
        
        // Remove the friendship
        friendshipRepository.delete(friendship.get());
        
        log.info("Friendship removed: {} removed {}", user.getUsername(), friend.getUsername());
    }
    
    @Transactional
    public void blockUser(User user, User userToBlock) {
        Optional<Friendship> existingFriendship = friendshipRepository.findFriendshipBetween(user, userToBlock);
        
        if (existingFriendship.isPresent()) {
            // Update existing friendship to blocked
            existingFriendship.get().block();
            friendshipRepository.save(existingFriendship.get());
        } else {
            // Create new blocked friendship
            Friendship blocked = Friendship.builder()
                    .user(user)
                    .friend(userToBlock)
                    .status(Friendship.FriendshipStatus.BLOCKED)
                    .isBlocked(true)
                    .build();
            friendshipRepository.save(blocked);
        }
        
        log.info("User blocked: {} blocked {}", user.getUsername(), userToBlock.getUsername());
    }
    
    // ========== FRIENDSHIP QUERIES ==========
    
    public List<User> getFriends(User user) {
        return friendshipRepository.findFriends(user);
    }
    
    public List<Friendship> getPendingRequests(User user) {
        return friendshipRepository.findByFriendAndStatus(user, Friendship.FriendshipStatus.PENDING);
    }
    
    public List<Friendship> getSentRequests(User user) {
        return friendshipRepository.findByUserAndStatus(user, Friendship.FriendshipStatus.PENDING);
    }
    
    public Long getFriendCount(User user) {
        return friendshipRepository.countFriends(user);
    }
    
    public boolean areFriends(User user1, User user2) {
        return friendshipRepository.areFriends(user1, user2);
    }
    
    public List<User> getMutualFriends(User user1, User user2) {
        return friendshipRepository.findMutualFriends(user1.getId(), user2.getId());
    }
    
    public List<User> getSuggestedFriends(User user) {
        return friendshipRepository.findSuggestedFriends(user.getId());
    }
    
    // ========== ACTIVITY FEED ==========
    
    @Transactional
    public void logActivity(User user, UserActivity.ActivityType type, String description, 
                           com.example.Brainio.entity.Lesson lesson, 
                           com.example.Brainio.entity.Achievement achievement,
                           com.example.Brainio.entity.Story story, 
                           Integer points) {
        UserActivity activity = UserActivity.builder()
                .user(user)
                .type(type)
                .description(description)
                .relatedLesson(lesson)
                .relatedAchievement(achievement)
                .relatedStory(story)
                .pointsEarned(points)
                .build();
        
        userActivityRepository.save(activity);
        
        // Generate automatic description if not provided
        if (description == null || description.trim().isEmpty()) {
            activity.setDescription(activity.generateDescription());
            userActivityRepository.save(activity);
        }
    }
    
    public List<UserActivity> getUserActivities(User user) {
        return userActivityRepository.findByUserAndIsVisibleTrueOrderByCreatedAtDesc(user);
    }
    
    public List<UserActivity> getFriendsActivities(User user) {
        return userActivityRepository.findFriendsActivities(user);
    }
    
    public List<UserActivity> getRecentFriendsActivities(User user, int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return userActivityRepository.findRecentFriendsActivities(user, since);
    }
    
    public List<UserActivity> getTodaysActivities(User user) {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return userActivityRepository.findTodaysActivities(user, startOfDay, endOfDay);
    }
    
    // ========== SOCIAL STATISTICS ==========
    
    public SocialStatistics getUserSocialStatistics(User user) {
        Long friendCount = getFriendCount(user);
        Long pendingRequestCount = (long) getPendingRequests(user).size();
        Long sentRequestCount = (long) getSentRequests(user).size();
        Long totalActivities = userActivityRepository.countByUser(user);
        Integer totalPointsFromActivities = userActivityRepository.getTotalPointsFromActivities(user);
        List<UserActivity> recentActivities = getRecentFriendsActivities(user, 24);
        
        return SocialStatistics.builder()
                .friendCount(friendCount)
                .pendingRequestCount(pendingRequestCount)
                .sentRequestCount(sentRequestCount)
                .totalActivities(totalActivities)
                .totalPointsFromActivities(totalPointsFromActivities != null ? totalPointsFromActivities : 0)
                .recentFriendsActivities(recentActivities.size())
                .mutualFriendsAvailable(!getSuggestedFriends(user).isEmpty())
                .build();
    }
    
    public List<User> getTopSocialUsers() {
        // Users with most friends
        return friendshipRepository.findUsersWithMostFriends().stream()
                .limit(10)
                .map(result -> (User) result[0])
                .toList();
    }
    
    public List<UserActivity> getPopularActivities() {
        // Most recent high-point activities
        return userActivityRepository.findByPointsEarnedGreaterThanEqualAndIsVisibleTrueOrderByPointsEarnedDesc(50)
                .stream()
                .limit(20)
                .toList();
    }
    
    // ========== HELPER METHODS ==========
    
    public FriendshipStatus getFriendshipStatus(User user, User otherUser) {
        Optional<Friendship> friendship = friendshipRepository.findFriendshipBetween(user, otherUser);
        
        if (friendship.isEmpty()) {
            return FriendshipStatus.NONE;
        }
        
        Friendship f = friendship.get();
        return switch (f.getStatus()) {
            case ACCEPTED -> FriendshipStatus.FRIENDS;
            case PENDING -> {
                if (f.getUser().getId().equals(user.getId())) {
                    yield FriendshipStatus.REQUEST_SENT;
                } else {
                    yield FriendshipStatus.REQUEST_RECEIVED;
                }
            }
            case BLOCKED -> FriendshipStatus.BLOCKED;
            case DECLINED -> FriendshipStatus.DECLINED;
        };
    }
    
    // ========== INNER CLASSES ==========
    
    public enum FriendshipStatus {
        NONE,               // No friendship relationship
        FRIENDS,            // Active friends
        REQUEST_SENT,       // User sent request to other user
        REQUEST_RECEIVED,   // Other user sent request to user
        BLOCKED,            // One user blocked the other
        DECLINED            // Request was declined
    }
    
    @lombok.Builder
    @lombok.Data
    public static class SocialStatistics {
        private Long friendCount;
        private Long pendingRequestCount;
        private Long sentRequestCount;
        private Long totalActivities;
        private Integer totalPointsFromActivities;
        private Integer recentFriendsActivities;
        private Boolean mutualFriendsAvailable;
    }
}
