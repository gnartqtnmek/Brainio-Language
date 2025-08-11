# Phase 2: Social Learning Features

## 🎯 Goal: Tạo community và social interaction như Duolingo

### 1. Friends System

```java
@Entity
public class Friendship {
    private Long id;
    private User requester;
    private User addressee;
    private FriendshipStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

public enum FriendshipStatus {
    PENDING, ACCEPTED, BLOCKED, REMOVED
}

@Entity
public class FriendActivity {
    private Long id;
    private User user;
    private ActivityType type;
    private String description;
    private Integer points;
    private LocalDateTime timestamp;
}

public enum ActivityType {
    LESSON_COMPLETED, STREAK_MILESTONE, ACHIEVEMENT_UNLOCKED, 
    CHALLENGE_COMPLETED, STORY_FINISHED, LEVEL_UP
}
```

### 2. Clubs/Groups System

```java
@Entity
public class Club {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private User owner;
    private Language language;
    private ClubType type;
    private Integer memberLimit = 50;
    private Boolean isPrivate = false;
    private LocalDateTime createdAt;
}

@Entity
public class ClubMembership {
    private Long id;
    private Club club;
    private User user;
    private ClubRole role;
    private LocalDateTime joinedAt;
    private Integer weeklyXP = 0;
}

public enum ClubRole {
    OWNER, ADMIN, MEMBER
}

@Entity
public class ClubChallenge {
    private Long id;
    private Club club;
    private String title;
    private String description;
    private Integer targetXP;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isActive = true;
}
```

### 3. Leaderboard System (Enhanced)

```java
@Entity
public class Leaderboard {
    private Long id;
    private LeaderboardType type;
    private LeaderboardScope scope;
    private LocalDate weekStart;
    private Boolean isActive = true;
}

@Entity
public class LeaderboardEntry {
    private Long id;
    private Leaderboard leaderboard;
    private User user;
    private Integer position;
    private Integer points;
    private Integer streakDays;
    private LocalDateTime lastUpdate;
}

public enum LeaderboardType {
    WEEKLY_XP, MONTHLY_XP, ALL_TIME_XP, CURRENT_STREAK, LONGEST_STREAK
}

public enum LeaderboardScope {
    GLOBAL, FRIENDS, CLUB, COUNTRY, LANGUAGE
}
```

### 4. Competition Features

```java
@Entity
public class Competition {
    private Long id;
    private String name;
    private String description;
    private CompetitionType type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxParticipants;
    private String rules; // JSON
    private String prizes; // JSON
}

@Entity
public class CompetitionParticipant {
    private Long id;
    private Competition competition;
    private User user;
    private Integer score = 0;
    private Integer position;
    private LocalDateTime joinedAt;
    private LocalDateTime lastActivity;
}

public enum CompetitionType {
    SPEED_ROUND,      // Complete exercises fast
    STREAK_BATTLE,    // Maintain streak longest
    XP_RACE,         // Earn most XP in timeframe
    ACCURACY_CHALLENGE, // Highest accuracy rate
    STORY_MARATHON   // Complete most stories
}
```

### 5. Social Feed System

```java
@Entity
public class SocialPost {
    private Long id;
    private User author;
    private PostType type;
    private String content;
    private String mediaUrl;
    private Integer likes = 0;
    private Integer comments = 0;
    private Boolean isPublic = true;
    private LocalDateTime createdAt;
}

@Entity
public class PostLike {
    private Long id;
    private SocialPost post;
    private User user;
    private LocalDateTime likedAt;
}

@Entity
public class PostComment {
    private Long id;
    private SocialPost post;
    private User user;
    private String content;
    private LocalDateTime createdAt;
}

public enum PostType {
    ACHIEVEMENT_SHARE, STREAK_MILESTONE, STORY_COMPLETION,
    LESSON_HIGHLIGHT, CLUB_ANNOUNCEMENT, CHALLENGE_VICTORY
}
```

### 6. API Endpoints for Social Features

```java
@RestController
@RequestMapping("/api/social")
public class SocialApiController {
    
    // Friends
    @GetMapping("/friends")
    @PostMapping("/friends/request")
    @PostMapping("/friends/{id}/accept")
    @DeleteMapping("/friends/{id}")
    @GetMapping("/friends/activities")
    
    // Clubs
    @GetMapping("/clubs")
    @PostMapping("/clubs")
    @GetMapping("/clubs/{id}")
    @PostMapping("/clubs/{id}/join")
    @DeleteMapping("/clubs/{id}/leave")
    @GetMapping("/clubs/{id}/leaderboard")
    
    // Competitions
    @GetMapping("/competitions")
    @PostMapping("/competitions/{id}/join")
    @GetMapping("/competitions/{id}/leaderboard")
    
    // Social feed
    @GetMapping("/feed")
    @PostMapping("/posts")
    @PostMapping("/posts/{id}/like")
    @PostMapping("/posts/{id}/comment")
    
    // Leaderboards
    @GetMapping("/leaderboards/{type}")
    @GetMapping("/leaderboards/friends")
    @GetMapping("/leaderboards/clubs/{clubId}")
}
```

## Implementation Priority

1. **Friends System** (3-4 days)
2. **Enhanced Leaderboards** (2-3 days)
3. **Clubs System** (4-5 days)
4. **Social Feed** (3-4 days)
5. **Competitions** (3-4 days)

## Technical Considerations

- **Real-time Updates**: WebSocket for live leaderboards
- **Push Notifications**: Firebase for mobile notifications
- **Caching**: Redis for leaderboard performance
- **Moderation**: Content filtering for social posts
