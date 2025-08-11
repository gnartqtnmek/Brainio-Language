package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.ClubMembership;
import com.example.Brainio.entity.User;

@Repository
public interface ClubMembershipRepository extends JpaRepository<ClubMembership, Long> {
    
    // Find membership between user and club
    Optional<ClubMembership> findByClubAndUser(Club club, User user);
    
    // Find all memberships for a club
    List<ClubMembership> findByClubOrderByJoinedAtAsc(Club club);
    
    // Find active memberships for a club
    List<ClubMembership> findByClubAndStatusOrderByTotalContributionDesc(Club club, ClubMembership.MembershipStatus status);
    
    // Find all clubs user is member of
    List<ClubMembership> findByUserAndStatusOrderByJoinedAtDesc(User user, ClubMembership.MembershipStatus status);
    
    // Find memberships by role
    List<ClubMembership> findByClubAndRoleAndStatusOrderByJoinedAtAsc(Club club, ClubMembership.MemberRole role, ClubMembership.MembershipStatus status);
    
    // Find pending membership requests for club
    List<ClubMembership> findByClubAndStatusOrderByJoinedAtAsc(Club club, ClubMembership.MembershipStatus status);
    
    // Count active members in club
    Long countByClubAndStatus(Club club, ClubMembership.MembershipStatus status);
    
    // Count total memberships for user (across all clubs)
    Long countByUserAndStatus(User user, ClubMembership.MembershipStatus status);
    
    // Find top contributors in club (by total contribution)
    List<ClubMembership> findTop10ByClubAndStatusOrderByTotalContributionDesc(Club club, ClubMembership.MembershipStatus status);
    
    // Find top weekly contributors in club
    List<ClubMembership> findTop10ByClubAndStatusOrderByWeeklyContributionDesc(Club club, ClubMembership.MembershipStatus status);
    
    // Find members who joined recently
    @Query("SELECT cm FROM ClubMembership cm WHERE cm.club = :club AND cm.status = 'ACTIVE' AND cm.joinedAt >= :sinceDate ORDER BY cm.joinedAt DESC")
    List<ClubMembership> findRecentMembers(@Param("club") Club club, @Param("sinceDate") LocalDateTime sinceDate);
    
    // Find active members in club (recently active)
    @Query("SELECT cm FROM ClubMembership cm WHERE cm.club = :club AND cm.status = 'ACTIVE' AND cm.lastActiveAt >= :sinceDate ORDER BY cm.lastActiveAt DESC")
    List<ClubMembership> findActiveMembersInClub(@Param("club") Club club, @Param("sinceDate") LocalDateTime sinceDate);
    
    // Find members with specific contribution range
    @Query("SELECT cm FROM ClubMembership cm WHERE cm.club = :club AND cm.status = 'ACTIVE' AND cm.totalContribution BETWEEN :minContribution AND :maxContribution ORDER BY cm.totalContribution DESC")
    List<ClubMembership> findMembersByContributionRange(@Param("club") Club club, @Param("minContribution") Integer minContribution, @Param("maxContribution") Integer maxContribution);
    
    // Find club admins and moderators
    @Query("SELECT cm FROM ClubMembership cm WHERE cm.club = :club AND cm.role IN ('ADMIN', 'MODERATOR', 'CREATOR') AND cm.status = 'ACTIVE' ORDER BY cm.role ASC, cm.joinedAt ASC")
    List<ClubMembership> findClubStaff(@Param("club") Club club);
    
    // Check if user is admin/moderator of club
    @Query("SELECT COUNT(cm) > 0 FROM ClubMembership cm WHERE cm.club = :club AND cm.user = :user AND cm.role IN ('ADMIN', 'MODERATOR', 'CREATOR') AND cm.status = 'ACTIVE'")
    boolean isClubStaff(@Param("club") Club club, @Param("user") User user);
    
    // Check if user can manage club
    @Query("SELECT COUNT(cm) > 0 FROM ClubMembership cm WHERE cm.club = :club AND cm.user = :user AND cm.role IN ('ADMIN', 'CREATOR') AND cm.status = 'ACTIVE'")
    boolean canManageClub(@Param("club") Club club, @Param("user") User user);
    
    // Find users who contributed most this week across all clubs
    @Query("SELECT cm.user, SUM(cm.weeklyContribution) as totalWeekly FROM ClubMembership cm WHERE cm.status = 'ACTIVE' GROUP BY cm.user ORDER BY totalWeekly DESC")
    List<Object[]> findTopWeeklyContributors();
    
    // Find most active club members (by last active date)
    @Query("SELECT cm FROM ClubMembership cm WHERE cm.status = 'ACTIVE' ORDER BY cm.lastActiveAt DESC")
    List<ClubMembership> findMostActiveMembers();
    
    // Calculate average contribution per member in club
    @Query("SELECT AVG(cm.totalContribution) FROM ClubMembership cm WHERE cm.club = :club AND cm.status = 'ACTIVE'")
    Double getAverageContribution(@Param("club") Club club);
    
    // Find member ranking in club (by total contribution)
    @Query("SELECT COUNT(cm) + 1 FROM ClubMembership cm WHERE cm.club = :club AND cm.status = 'ACTIVE' AND cm.totalContribution > :userContribution")
    Integer getMemberRank(@Param("club") Club club, @Param("userContribution") Integer userContribution);
    
    // Reset weekly contributions for all members (weekly maintenance)
    @Query("UPDATE ClubMembership cm SET cm.weeklyContribution = 0, cm.updatedAt = :resetTime WHERE cm.status = 'ACTIVE'")
    void resetWeeklyContributions(@Param("resetTime") LocalDateTime resetTime);
    
    // Find members who haven't been active recently (for engagement)
    @Query("SELECT cm FROM ClubMembership cm WHERE cm.status = 'ACTIVE' AND cm.lastActiveAt < :cutoffDate ORDER BY cm.lastActiveAt ASC")
    List<ClubMembership> findInactiveMembers(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Find members with zero contribution (need encouragement)
    List<ClubMembership> findByClubAndStatusAndTotalContributionOrderByJoinedAtDesc(Club club, ClubMembership.MembershipStatus status, Integer totalContribution);
}
