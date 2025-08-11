# Phase 1: Enhanced Learning Experience

## 🎯 Goal: Làm cho learning experience tương tự Duolingo

### 1. Audio & Speaking System

#### A. Audio Exercises
```java
// New entity
@Entity
public class Audio {
    private Long id;
    private String audioUrl;
    private String text;
    private String language;
    private ExerciseType type; // LISTENING, PRONUNCIATION
}

// Update Exercise entity
@Entity
public class Exercise {
    // ... existing fields
    @OneToOne
    private Audio audio;
    private Boolean hasAudio = false;
}
```

#### B. Speaking Practice
```java
@Entity
public class SpeechResult {
    private Long id;
    private User user;
    private Exercise exercise;
    private String recordedAudioUrl;
    private Double accuracyScore;
    private String feedback;
    private LocalDateTime recordedAt;
}

// API endpoints
@PostMapping("/api/exercises/{id}/submit-speech")
@PostMapping("/api/exercises/{id}/practice-pronunciation")
```

### 2. Stories Feature

```java
@Entity
public class Story {
    private Long id;
    private String title;
    private String description;
    private Language language;
    private Integer difficulty; // 1-5
    private String content; // JSON format
    private Boolean isActive = true;
}

@Entity
public class StoryProgress {
    private Long id;
    private User user;
    private Story story;
    private Integer currentSlide = 0;
    private Boolean completed = false;
    private Integer score = 0;
}
```

### 3. Achievement System

```java
@Entity
public class Achievement {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private AchievementType type;
    private Integer requirement; // points, days, etc.
    private String badgeColor;
}

@Entity
public class UserAchievement {
    private Long id;
    private User user;
    private Achievement achievement;
    private LocalDateTime unlockedAt;
    private Boolean isDisplayed = true;
}

// Achievement types
public enum AchievementType {
    STREAK_MILESTONE,     // 7-day, 30-day, 100-day streak
    POINTS_MILESTONE,     // 1000, 5000, 10000 points
    LESSONS_COMPLETED,    // 10, 50, 100 lessons
    PERFECT_LESSON,       // 100% score in lesson
    EARLY_BIRD,          // Study before 9 AM
    NIGHT_OWL,           // Study after 10 PM
    WEEKEND_WARRIOR,     // Study on weekends
    LANGUAGE_LOVER       // Start multiple languages
}
```

### 4. Daily Challenge System

```java
@Entity
public class DailyChallenge {
    private Long id;
    private LocalDate challengeDate;
    private ChallengeType type;
    private String description;
    private Integer targetValue;
    private Integer rewardPoints;
    private Boolean isActive = true;
}

@Entity 
public class UserDailyChallenge {
    private Long id;
    private User user;
    private DailyChallenge challenge;
    private Integer currentProgress = 0;
    private Boolean completed = false;
    private LocalDateTime completedAt;
}

public enum ChallengeType {
    COMPLETE_LESSONS,     // Complete X lessons
    EARN_POINTS,         // Earn X points
    PERFECT_EXERCISES,   // Get X exercises perfect
    STUDY_MINUTES,       // Study for X minutes
    MAINTAIN_STREAK      // Don't break streak
}
```

### 5. Enhanced Exercise Types

```java
// Extend ExerciseType enum
public enum ExerciseType {
    // Existing
    MULTIPLE_CHOICE, TRUE_FALSE, FILL_BLANK, TRANSLATION,
    
    // New Duolingo-style
    LISTENING,           // Listen and type what you hear
    SPEAKING,            // Record pronunciation 
    SENTENCE_BUILDING,   // Arrange words to form sentence
    IMAGE_MATCHING,      // Match image to word
    CONVERSATION,        // Interactive dialogue
    STORY_COMPREHENSION, // Answer questions about story
    PRONUNCIATION_PRACTICE // Repeat after audio
}
```

### 6. REST API Extensions

```java
@RestController
@RequestMapping("/api/v2")
public class DuolingoStyleApiController {
    
    // Audio exercises
    @GetMapping("/exercises/{id}/audio")
    @PostMapping("/exercises/{id}/speech-submit")
    
    // Stories
    @GetMapping("/stories")
    @GetMapping("/stories/{id}")
    @PostMapping("/stories/{id}/progress")
    
    // Achievements
    @GetMapping("/achievements")
    @GetMapping("/user/achievements")
    @PostMapping("/achievements/{id}/claim")
    
    // Daily challenges
    @GetMapping("/daily-challenges")
    @PostMapping("/daily-challenges/{id}/progress")
    
    // Enhanced progress
    @GetMapping("/user/stats")
    @GetMapping("/user/weekly-progress")
    @GetMapping("/user/learning-calendar")
}
```

## Implementation Priority

1. **Audio System** (3-4 days)
2. **Achievement System** (2-3 days) 
3. **Daily Challenges** (2-3 days)
4. **Stories Feature** (3-4 days)
5. **Enhanced Exercise Types** (3-4 days)

## Technical Requirements

- **File Storage**: AWS S3 for audio files
- **Speech Recognition**: Google Speech-to-Text API
- **Audio Processing**: FFmpeg for audio conversion
- **Real-time**: WebSocket for live features

## Database Migration

```sql
-- Add audio support
ALTER TABLE exercises ADD COLUMN audio_url VARCHAR(500);
ALTER TABLE exercises ADD COLUMN has_audio BOOLEAN DEFAULT FALSE;

-- Achievement tables
CREATE TABLE achievements (...);
CREATE TABLE user_achievements (...);

-- Story tables  
CREATE TABLE stories (...);
CREATE TABLE story_progress (...);

-- Challenge tables
CREATE TABLE daily_challenges (...);
CREATE TABLE user_daily_challenges (...);
```
