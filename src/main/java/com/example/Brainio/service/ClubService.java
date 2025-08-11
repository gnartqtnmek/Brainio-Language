package com.example.Brainio.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.ClubMembership;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.ClubMembershipRepository;
import com.example.Brainio.repository.ClubRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClubService {
    
    private final ClubRepository clubRepository;
    private final ClubMembershipRepository membershipRepository;
    private final NotificationService notificationService;
    private final AchievementService achievementService;
    
    // ========== CLUB MANAGEMENT ==========
    
    @Transactional
    public Club createClub(User creator, String name, String description, Language language,
                          Club.ClubType type, Club.ClubPrivacy privacy, Integer maxMembers,
                          Integer weeklyGoal) {
        
        // Validate input
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Club name is required");
        }
        
        if (maxMembers == null || maxMembers < 1 || maxMembers > 200) {
            throw new RuntimeException("Max members must be between 1 and 200");
        }
        
        Club club = Club.builder()
                .name(name.trim())
                .description(description)
                .creator(creator)
                .language(language)
                .type(type != null ? type : Club.ClubType.STUDY_GROUP)
                .privacy(privacy != null ? privacy : Club.ClubPrivacy.PUBLIC)
                .maxMembers(maxMembers)
                .weeklyGoal(weeklyGoal != null ? weeklyGoal : 1000)
                .memberCount(1) // Creator is first member
                .build();
        
        Club savedClub = clubRepository.save(club);
        
        // Create membership for creator
        ClubMembership creatorMembership = ClubMembership.builder()
                .club(savedClub)
                .user(creator)
                .role(ClubMembership.MemberRole.CREATOR)
                .status(ClubMembership.MembershipStatus.ACTIVE)
                .build();
        
        membershipRepository.save(creatorMembership);
        
        // Log activity
        // socialService.logActivity(creator, UserActivity.ActivityType.CLUB_CREATED, ...);
        
        log.info("Club created: {} by {}", savedClub.getName(), creator.getUsername());
        return savedClub;
    }
    
    @Transactional
    public ClubMembership joinClub(User user, Long clubId, String message) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        
        // Check if user is already a member
        Optional<ClubMembership> existingMembership = membershipRepository.findByClubAndUser(club, user);
        if (existingMembership.isPresent()) {
            ClubMembership membership = existingMembership.get();
            if (membership.getStatus() == ClubMembership.MembershipStatus.ACTIVE) {
                throw new RuntimeException("You are already a member of this club");
            }
            if (membership.getStatus() == ClubMembership.MembershipStatus.PENDING) {
                throw new RuntimeException("You already have a pending request for this club");
            }
        }
        
        // Check if club has space
        if (club.isFull()) {
            throw new RuntimeException("Club is full");
        }
        
        ClubMembership.MembershipStatus status;
        boolean notifyAdmins = false;
        
        if (club.getPrivacy() == Club.ClubPrivacy.PUBLIC) {
            status = ClubMembership.MembershipStatus.ACTIVE;
            club.incrementMemberCount();
            clubRepository.save(club);
        } else {
            status = ClubMembership.MembershipStatus.PENDING;
            notifyAdmins = true;
        }
        
        ClubMembership membership = ClubMembership.builder()
                .club(club)
                .user(user)
                .role(ClubMembership.MemberRole.MEMBER)
                .status(status)
                .joinMessage(message)
                .build();
        
        ClubMembership saved = membershipRepository.save(membership);
        
        if (notifyAdmins) {
            // Notify club creator about join request
            notificationService.sendClubJoinRequestNotification(club.getCreator(), club, user);
        }
        
        // Check achievements if joined successfully
        if (status == ClubMembership.MembershipStatus.ACTIVE) {
            achievementService.checkAndUnlockAchievements(user, AchievementService.AchievementTrigger.PROFILE_UPDATE);
        }
        
        log.info("User {} joined club {} with status {}", user.getUsername(), club.getName(), status);
        return saved;
    }
    
    @Transactional
    public void leaveClub(User user, Long clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        
        ClubMembership membership = membershipRepository.findByClubAndUser(club, user)
                .orElseThrow(() -> new RuntimeException("You are not a member of this club"));
        
        if (membership.getRole() == ClubMembership.MemberRole.CREATOR) {
            throw new RuntimeException("Creator cannot leave the club. Transfer ownership first or delete the club.");
        }
        
        membership.leave();
        membershipRepository.save(membership);
        
        // Update club member count
        club.decrementMemberCount();
        clubRepository.save(club);
        
        log.info("User {} left club {}", user.getUsername(), club.getName());
    }
    
    @Transactional
    public void approveMembership(User admin, Long membershipId) {
        ClubMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new RuntimeException("Membership not found"));
        
        // Verify admin has permission
        if (!membershipRepository.canManageClub(membership.getClub(), admin)) {
            throw new RuntimeException("You don't have permission to manage this club");
        }
        
        if (membership.getStatus() != ClubMembership.MembershipStatus.PENDING) {
            throw new RuntimeException("Membership is not pending");
        }
        
        if (membership.getClub().isFull()) {
            throw new RuntimeException("Club is full");
        }
        
        membership.activate();
        membershipRepository.save(membership);
        
        // Update club member count
        membership.getClub().incrementMemberCount();
        clubRepository.save(membership.getClub());
        
        // Notify user
        // notificationService.sendClubApprovalNotification(membership.getUser(), membership.getClub());
        
        log.info("Membership approved: {} joined {}", membership.getUser().getUsername(), membership.getClub().getName());
    }
    
    @Transactional
    public void addMemberPoints(User user, Club club, Integer points) {
        ClubMembership membership = membershipRepository.findByClubAndUser(club, user)
                .orElseThrow(() -> new RuntimeException("User is not a member of this club"));
        
        if (!membership.isActive()) {
            return; // Don't add points for inactive members
        }
        
        membership.addContribution(points);
        membershipRepository.save(membership);
        
        // Update club points
        club.addWeeklyPoints(points);
        clubRepository.save(club);
        
        // Check if club reached weekly goal
        if (club.hasWeeklyGoalMet()) {
            notifyClubGoalReached(club);
        }
        
        log.debug("Added {} points to user {} in club {}", points, user.getUsername(), club.getName());
    }
    
    private void notifyClubGoalReached(Club club) {
        List<ClubMembership> activeMembers = membershipRepository.findByClubAndStatusOrderByTotalContributionDesc(
                club, ClubMembership.MembershipStatus.ACTIVE);
        
        for (ClubMembership membership : activeMembers) {
            notificationService.sendClubGoalReachedNotification(membership.getUser(), club);
        }
    }
    
    // ========== CLUB QUERIES ==========
    
    public List<Club> getAllClubs() {
        return clubRepository.findByIsActiveTrueOrderByMemberCountDesc();
    }
    
    public List<Club> getPopularClubs() {
        return clubRepository.findByIsActiveTrueOrderByTotalPointsDesc();
    }
    
    public List<Club> getJoinableClubs(User user) {
        return clubRepository.findJoinableClubs(user);
    }
    
    public List<Club> getUserClubs(User user) {
        return clubRepository.findUserClubs(user);
    }
    
    public List<Club> searchClubs(String searchTerm) {
        return clubRepository.searchClubs(searchTerm);
    }
    
    public List<Club> getClubsByLanguage(Language language) {
        return clubRepository.findByLanguageAndIsActiveTrueOrderByMemberCountDesc(language);
    }
    
    public List<Club> getClubsByType(Club.ClubType type) {
        return clubRepository.findByTypeAndIsActiveTrueOrderByMemberCountDesc(type);
    }
    
    public List<Club> getRecommendedClubs(User user, Language language) {
        return clubRepository.findRecommendedClubs(user, language);
    }
    
    // ========== MEMBERSHIP QUERIES ==========
    
    public List<ClubMembership> getClubMembers(Club club) {
        return membershipRepository.findByClubAndStatusOrderByTotalContributionDesc(
                club, ClubMembership.MembershipStatus.ACTIVE);
    }
    
    public List<ClubMembership> getTopContributors(Club club) {
        return membershipRepository.findTop10ByClubAndStatusOrderByTotalContributionDesc(
                club, ClubMembership.MembershipStatus.ACTIVE);
    }
    
    public List<ClubMembership> getWeeklyTopContributors(Club club) {
        return membershipRepository.findTop10ByClubAndStatusOrderByWeeklyContributionDesc(
                club, ClubMembership.MembershipStatus.ACTIVE);
    }
    
    public List<ClubMembership> getPendingRequests(Club club) {
        return membershipRepository.findByClubAndStatusOrderByJoinedAtAsc(
                club, ClubMembership.MembershipStatus.PENDING);
    }
    
    public List<ClubMembership> getUserMemberships(User user) {
        return membershipRepository.findByUserAndStatusOrderByJoinedAtDesc(
                user, ClubMembership.MembershipStatus.ACTIVE);
    }
    
    public boolean isClubMember(User user, Club club) {
        Optional<ClubMembership> membership = membershipRepository.findByClubAndUser(club, user);
        return membership.isPresent() && membership.get().isActive();
    }
    
    public boolean canManageClub(User user, Club club) {
        return membershipRepository.canManageClub(club, user);
    }
    
    // ========== WEEKLY RESET ==========
    
    @Transactional
    public void resetWeeklyContributions() {
        // Reset all clubs' weekly points
        List<Club> allClubs = clubRepository.findByIsActiveTrueOrderByCreatedAtAsc();
        for (Club club : allClubs) {
            club.setCurrentWeeklyPoints(0);
            club.setUpdatedAt(LocalDateTime.now());
        }
        clubRepository.saveAll(allClubs);
        
        // Reset all members' weekly contributions
        membershipRepository.resetWeeklyContributions(LocalDateTime.now());
        
        log.info("Weekly contributions reset for all clubs and members");
    }
    
    // ========== STATISTICS ==========
    
    public ClubStatistics getClubStatistics(Club club) {
        Long totalMembers = membershipRepository.countByClubAndStatus(club, ClubMembership.MembershipStatus.ACTIVE);
        Double avgContribution = membershipRepository.getAverageContribution(club);
        List<ClubMembership> recentMembers = membershipRepository.findRecentMembers(club, LocalDateTime.now().minusDays(7));
        List<ClubMembership> activeMembers = membershipRepository.findActiveMembersInClub(club, LocalDateTime.now().minusDays(1));
        
        return ClubStatistics.builder()
                .totalMembers(totalMembers)
                .averageContribution(avgContribution != null ? avgContribution : 0.0)
                .recentNewMembers(recentMembers.size())
                .activeMembersToday(activeMembers.size())
                .weeklyProgress(club.getWeeklyProgress())
                .isGoalMet(club.hasWeeklyGoalMet())
                .build();
    }
    
    @lombok.Builder
    @lombok.Data
    public static class ClubStatistics {
        private Long totalMembers;
        private Double averageContribution;
        private Integer recentNewMembers;
        private Integer activeMembersToday;
        private Double weeklyProgress;
        private Boolean isGoalMet;
    }
}
