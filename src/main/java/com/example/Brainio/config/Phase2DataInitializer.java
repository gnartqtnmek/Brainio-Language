package com.example.Brainio.config;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.example.Brainio.entity.Club;
import com.example.Brainio.entity.ClubMembership;
import com.example.Brainio.entity.Language;
import com.example.Brainio.entity.League;
import com.example.Brainio.entity.User;
import com.example.Brainio.repository.ClubMembershipRepository;
import com.example.Brainio.repository.ClubRepository;
import com.example.Brainio.repository.LanguageRepository;
import com.example.Brainio.repository.LeagueRepository;
import com.example.Brainio.repository.UserRepository;
import com.example.Brainio.service.LeagueService;
import com.example.Brainio.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Order(3) // Run after Phase1DataInitializer
@RequiredArgsConstructor
@Slf4j
public class Phase2DataInitializer implements CommandLineRunner {
    
    private final LeagueRepository leagueRepository;
    private final ClubRepository clubRepository;
    private final ClubMembershipRepository clubMembershipRepository;
    private final UserRepository userRepository;
    private final LanguageRepository languageRepository;
    private final LeagueService leagueService;
    private final NotificationService notificationService;
    
    @Override
    public void run(String... args) throws Exception {
        if (shouldInitialize()) {
            log.info("Initializing Phase 2 sample data...");
            
            initializeLeagues();
            initializeSampleClubs();
            
            log.info("Phase 2 sample data initialization completed!");
        }
    }
    
    private boolean shouldInitialize() {
        // Initialize if no leagues exist
        return leagueRepository.count() == 0;
    }
    
    private void initializeLeagues() {
        log.info("Creating league system...");
        leagueService.initializeLeagues();
        
        // Verify leagues were created
        List<League> leagues = leagueRepository.findByIsActiveTrueOrderByTierAsc();
        log.info("Created {} leagues: {}", leagues.size(), 
                leagues.stream().map(l -> l.getTier().name()).toList());
    }
    
    private void initializeSampleClubs() {
        log.info("Creating sample clubs...");
        
        // Get languages and users for sample data
        Language english = languageRepository.findByCode("en").orElse(null);
        Language spanish = languageRepository.findByCode("es").orElse(null);
        Language french = languageRepository.findByCode("fr").orElse(null);
        
        // Get some users to be club creators
        List<User> users = userRepository.findAll().stream().limit(5).toList();
        if (users.isEmpty()) {
            log.warn("No users found for creating sample clubs");
            return;
        }
        
        // Create diverse sample clubs
        createSampleClub(users.get(0), "English Beginners", 
                "A friendly club for English language beginners", 
                english, Club.ClubType.BEGINNER_FRIENDLY, Club.ClubPrivacy.PUBLIC, 30, 800);
        
        createSampleClub(users.get(1 % users.size()), "Spanish Conversation", 
                "Practice Spanish conversation skills", 
                spanish, Club.ClubType.LANGUAGE_SPECIFIC, Club.ClubPrivacy.PUBLIC, 25, 1200);
        
        createSampleClub(users.get(2 % users.size()), "Learning Champions", 
                "Competitive learners aiming for excellence", 
                null, Club.ClubType.COMPETITIVE, Club.ClubPrivacy.PUBLIC, 50, 2000);
        
        createSampleClub(users.get(3 % users.size()), "Study Buddies", 
                "Casual learners supporting each other", 
                null, Club.ClubType.CASUAL, Club.ClubPrivacy.PUBLIC, 20, 600);
        
        if (french != null) {
            createSampleClub(users.get(4 % users.size()), "French Culture Club", 
                    "Learn French while exploring French culture", 
                    french, Club.ClubType.LANGUAGE_SPECIFIC, Club.ClubPrivacy.REQUEST, 15, 1000);
        }
        
        // Create a professional development club
        createSampleClub(users.get(0), "Business Language", 
                "Professional language skills for career growth", 
                english, Club.ClubType.PROFESSIONAL, Club.ClubPrivacy.REQUEST, 40, 1500);
        
        log.info("Created {} sample clubs", clubRepository.count());
    }
    
    private void createSampleClub(User creator, String name, String description, 
                                Language language, Club.ClubType type, Club.ClubPrivacy privacy,
                                Integer maxMembers, Integer weeklyGoal) {
        
        // Check if club already exists
        if (clubRepository.searchClubs(name).stream()
                .anyMatch(club -> club.getName().equalsIgnoreCase(name))) {
            return; // Club already exists
        }
        
        Club club = Club.builder()
                .name(name)
                .description(description)
                .creator(creator)
                .language(language)
                .type(type)
                .privacy(privacy)
                .maxMembers(maxMembers)
                .weeklyGoal(weeklyGoal)
                .memberCount(1) // Creator is first member
                .iconUrl("/images/clubs/" + type.name().toLowerCase() + ".png")
                .build();
        
        Club savedClub = clubRepository.save(club);
        
        // Create creator membership
        ClubMembership creatorMembership = ClubMembership.builder()
                .club(savedClub)
                .user(creator)
                .role(ClubMembership.MemberRole.CREATOR)
                .status(ClubMembership.MembershipStatus.ACTIVE)
                .build();
        
        clubMembershipRepository.save(creatorMembership);
        
        // Add some sample members to public clubs
        if (privacy == Club.ClubPrivacy.PUBLIC && maxMembers > 5) {
            addSampleMembersToClub(savedClub, creator);
        }
        
        log.debug("Created club: {} (Creator: {})", name, creator.getUsername());
    }
    
    private void addSampleMembersToClub(Club club, User creator) {
        // Get some users to join as members (excluding creator)
        List<User> potentialMembers = userRepository.findAll().stream()
                .filter(user -> !user.getId().equals(creator.getId()))
                .limit(Math.min(5, club.getMaxMembers() - 1)) // Don't exceed max members
                .toList();
        
        for (User member : potentialMembers) {
            // Check if user is already a member
            if (clubMembershipRepository.findByClubAndUser(club, member).isPresent()) {
                continue;
            }
            
            ClubMembership membership = ClubMembership.builder()
                    .club(club)
                    .user(member)
                    .role(ClubMembership.MemberRole.MEMBER)
                    .status(ClubMembership.MembershipStatus.ACTIVE)
                    .totalContribution((int) (Math.random() * 500)) // Random contribution
                    .weeklyContribution((int) (Math.random() * 100)) // Random weekly contribution
                    .joinedAt(LocalDateTime.now().minusDays((long) (Math.random() * 30))) // Random join date
                    .build();
            
            clubMembershipRepository.save(membership);
            
            // Update club member count
            club.setMemberCount(club.getMemberCount() + 1);
            club.setTotalPoints(club.getTotalPoints() + membership.getTotalContribution());
            club.setCurrentWeeklyPoints(club.getCurrentWeeklyPoints() + membership.getWeeklyContribution());
        }
        
        clubRepository.save(club);
        
        log.debug("Added {} members to club: {}", potentialMembers.size(), club.getName());
    }
}
