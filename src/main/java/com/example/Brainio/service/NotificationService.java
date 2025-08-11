package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Achievement;
import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.Friendship;
import com.example.Brainio.entity.League;
import com.example.Brainio.entity.Notification;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    // ========== NOTIFICATION CREATION ==========
    
    @Transactional
    public Notification createNotification(User user, Notification.NotificationType type, 
                                         String title, String message, String actionUrl,
                                         Notification.NotificationPriority priority,
                                         User sender, boolean isActionable,
                                         LocalDateTime expiresAt) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title != null ? title : type.getDefaultTitle())
                .message(message)
                .actionUrl(actionUrl)
                .priority(priority != null ? priority : Notification.NotificationPriority.NORMAL)
                .sender(sender)
                .isActionable(isActionable)
                .expiresAt(expiresAt)
                .build();
        
        return notificationRepository.save(notification);
    }
    
    // ========== FRIENDSHIP NOTIFICATIONS ==========
    
    public void sendFriendRequestNotification(User recipient, User sender, Friendship friendship) {
        Notification notification = createNotification(
            recipient,
            Notification.NotificationType.FRIEND_REQUEST,
            "Friend Request",
            sender.getFirstName() + " " + sender.getLastName() + " wants to be your friend!",
            "/friends/requests",
            Notification.NotificationPriority.NORMAL,
            sender,
            true, // actionable
            LocalDateTime.now().plusDays(7) // expires in 7 days
        );
        
        notification.setRelatedFriendship(friendship);
        notificationRepository.save(notification);
    }
    
    public void sendFriendAcceptedNotification(User recipient, User accepter) {
        createNotification(
            recipient,
            Notification.NotificationType.FRIEND_ACCEPTED,
            "Friend Request Accepted",
            accepter.getFirstName() + " " + accepter.getLastName() + " accepted your friend request!",
            "/friends",
            Notification.NotificationPriority.NORMAL,
            accepter,
            false,
            null
        );
    }
    
    public void sendFriendActivityNotification(User recipient, User friend, String activity) {
        createNotification(
            recipient,
            Notification.NotificationType.FRIEND_ACTIVITY,
            "Friend Activity",
            friend.getFirstName() + " " + activity,
            "/activity",
            Notification.NotificationPriority.LOW,
            friend,
            false,
            LocalDateTime.now().plusDays(3)
        );
    }
    
    // ========== ACHIEVEMENT NOTIFICATIONS ==========
    
    public void sendAchievementUnlockedNotification(User user, Achievement achievement) {
        Notification notification = createNotification(
            user,
            Notification.NotificationType.ACHIEVEMENT_UNLOCKED,
            "Achievement Unlocked!",
            "Congratulations! You've unlocked: " + achievement.getName(),
            "/achievements",
            Notification.NotificationPriority.HIGH,
            null,
            false,
            null
        );
        
        notification.setRelatedAchievement(achievement);
        notificationRepository.save(notification);
    }
    
    public void sendLevelUpNotification(User user, int newLevel) {
        createNotification(
            user,
            Notification.NotificationType.LEVEL_UP,
            "Level Up!",
            "Amazing! You've reached level " + newLevel + "!",
            "/profile",
            Notification.NotificationPriority.HIGH,
            null,
            false,
            null
        );
    }
    
    public void sendStreakMilestoneNotification(User user, int streakDays) {
        createNotification(
            user,
            Notification.NotificationType.STREAK_MILESTONE,
            "Streak Milestone!",
            "Incredible! You've maintained a " + streakDays + "-day learning streak!",
            "/profile",
            Notification.NotificationPriority.HIGH,
            null,
            false,
            null
        );
    }
    
    // ========== CLUB NOTIFICATIONS ==========
    
    public void sendClubInvitationNotification(User recipient, Club club, User inviter) {
        createNotification(
            recipient,
            Notification.NotificationType.CLUB_INVITATION,
            "Club Invitation",
            inviter.getFirstName() + " invited you to join " + club.getName(),
            "/clubs/" + club.getId(),
            Notification.NotificationPriority.NORMAL,
            inviter,
            true,
            LocalDateTime.now().plusDays(7)
        );
    }
    
    public void sendClubJoinRequestNotification(User clubCreator, Club club, User requester) {
        createNotification(
            clubCreator,
            Notification.NotificationType.CLUB_REQUEST,
            "Club Join Request",
            requester.getFirstName() + " wants to join " + club.getName(),
            "/clubs/" + club.getId() + "/manage",
            Notification.NotificationPriority.NORMAL,
            requester,
            true,
            LocalDateTime.now().plusDays(7)
        );
    }
    
    public void sendClubGoalReachedNotification(User member, Club club) {
        createNotification(
            member,
            Notification.NotificationType.CLUB_GOAL_REACHED,
            "Club Goal Reached!",
            club.getName() + " has reached its weekly goal! Great teamwork!",
            "/clubs/" + club.getId(),
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            null
        );
    }
    
    public void sendClubChallengeNotification(User member, Club club, String challengeTitle) {
        createNotification(
            member,
            Notification.NotificationType.CLUB_CHALLENGE,
            "Club Challenge",
            "New challenge in " + club.getName() + ": " + challengeTitle,
            "/clubs/" + club.getId() + "/challenges",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            LocalDateTime.now().plusDays(7)
        );
    }
    
    // ========== LEAGUE NOTIFICATIONS ==========
    
    public void sendLeaguePromotionNotification(User user, League newLeague) {
        createNotification(
            user,
            Notification.NotificationType.LEAGUE_PROMOTION,
            "League Promotion!",
            "Congratulations! You've been promoted to " + newLeague.getTier().getDisplayName() + "!",
            "/leagues",
            Notification.NotificationPriority.HIGH,
            null,
            false,
            null
        );
    }
    
    public void sendLeagueRelegationNotification(User user, League newLeague) {
        createNotification(
            user,
            Notification.NotificationType.LEAGUE_RELEGATION,
            "League Update",
            "You've been moved to " + newLeague.getTier().getDisplayName() + ". Keep practicing to climb back up!",
            "/leagues",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            null
        );
    }
    
    public void sendLeagueWeekEndNotification(User user, League league, long hoursRemaining) {
        createNotification(
            user,
            Notification.NotificationType.LEAGUE_WEEK_END,
            "League Week Ending Soon",
            "Only " + hoursRemaining + " hours left in " + league.getTier().getDisplayName() + "! Keep learning to secure your position!",
            "/leagues",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            LocalDateTime.now().plusHours(hoursRemaining + 1)
        );
    }
    
    // ========== CHALLENGE NOTIFICATIONS ==========
    
    public void sendDailyChallengeNotification(User user, String challengeTitle) {
        createNotification(
            user,
            Notification.NotificationType.DAILY_CHALLENGE,
            "Daily Challenge",
            "New daily challenge available: " + challengeTitle,
            "/challenges/daily",
            Notification.NotificationPriority.LOW,
            null,
            false,
            LocalDateTime.now().plusDays(1)
        );
    }
    
    public void sendChallengeReminderNotification(User user, String challengeTitle, long hoursRemaining) {
        createNotification(
            user,
            Notification.NotificationType.CHALLENGE_REMINDER,
            "Challenge Reminder",
            "Don't forget: " + challengeTitle + " ends in " + hoursRemaining + " hours!",
            "/challenges",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            LocalDateTime.now().plusHours(hoursRemaining + 1)
        );
    }
    
    public void sendChallengeCompletedNotification(User user, String challengeTitle, int pointsEarned) {
        createNotification(
            user,
            Notification.NotificationType.CHALLENGE_COMPLETED,
            "Challenge Completed!",
            "Great job! You completed '" + challengeTitle + "' and earned " + pointsEarned + " points!",
            "/challenges",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            null
        );
    }
    
    // ========== LEARNING NOTIFICATIONS ==========
    
    public void sendStudyReminderNotification(User user) {
        createNotification(
            user,
            Notification.NotificationType.STUDY_REMINDER,
            "Time to Study!",
            "Don't break your streak! Take a few minutes to practice today.",
            "/dashboard",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            LocalDateTime.now().plusHours(6)
        );
    }
    
    public void sendComebackReminderNotification(User user, int daysAway) {
        createNotification(
            user,
            Notification.NotificationType.COMEBACK_REMINDER,
            "We Miss You!",
            "It's been " + daysAway + " days since your last lesson. Come back and continue your learning journey!",
            "/dashboard",
            Notification.NotificationPriority.NORMAL,
            null,
            false,
            LocalDateTime.now().plusDays(3)
        );
    }
    
    public void sendNewLessonNotification(User user, String lessonTitle) {
        createNotification(
            user,
            Notification.NotificationType.LESSON_AVAILABLE,
            "New Lesson Available",
            "A new lesson is ready: " + lessonTitle,
            "/lessons",
            Notification.NotificationPriority.LOW,
            null,
            false,
            LocalDateTime.now().plusDays(7)
        );
    }
    
    // ========== NOTIFICATION MANAGEMENT ==========
    
    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }
    
    public List<Notification> getActionableNotifications(User user) {
        return notificationRepository.findByUserAndIsActionableTrueAndIsReadFalseOrderByCreatedAtDesc(user);
    }
    
    public Long getUnreadCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }
    
    public Long getActionableCount(User user) {
        return notificationRepository.countByUserAndIsActionableTrueAndIsReadFalse(user);
    }
    
    @Transactional
    public void markAsRead(Long notificationId, User user) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            if (notification.getUser().getId().equals(user.getId())) {
                notification.markAsRead();
                notificationRepository.save(notification);
            }
        });
    }
    
    @Transactional
    public void markAllAsRead(User user) {
        notificationRepository.markAllAsReadForUser(user, LocalDateTime.now());
    }
    
    @Transactional
    public void cleanupExpiredNotifications() {
        notificationRepository.deleteExpiredNotifications(LocalDateTime.now());
    }
    
    @Transactional
    public void cleanupOldNotifications(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        notificationRepository.deleteOldReadNotifications(cutoffDate);
    }
    
    // ========== STATISTICS ==========
    
    public NotificationStatistics getUserNotificationStatistics(User user) {
        Long totalNotifications = (long) getUserNotifications(user).size();
        Long unreadCount = getUnreadCount(user);
        Long actionableCount = getActionableCount(user);
        List<Notification> recentNotifications = notificationRepository.findRecentNotifications(user, LocalDateTime.now().minusHours(24));
        
        return NotificationStatistics.builder()
                .totalNotifications(totalNotifications)
                .unreadCount(unreadCount)
                .actionableCount(actionableCount)
                .recentNotifications(recentNotifications.size())
                .build();
    }
    
    @lombok.Builder
    @lombok.Data
    public static class NotificationStatistics {
        private Long totalNotifications;
        private Long unreadCount;
        private Long actionableCount;
        private Integer recentNotifications;
    }
}
